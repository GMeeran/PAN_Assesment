package com.example.pan;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Critical integration tests:
 * 1) Create returns masked PAN (no plaintext, no "pan" field).
 * 2) Search by full PAN finds the record.
 * 3) Search by last4 returns matches.
 * 4) Invalid PAN -> 400.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        // Base64 of 32 zero bytes (deterministic test key; single '=' padding; length 44)
        "crypto.master-key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
        "logging.level.org.springframework.web=WARN"
})
class CardApiIT {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    @Test
    void create_returnsMasked_notPlaintext_andNoPanField() throws Exception {
        String pan = "4111111111111111";
        var body = Map.of("cardholderName","Alice","pan", pan);

        mvc.perform(post("/api/cards")
                        .contentType("application/json")
                        .content(om.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cardholderName", is("Alice")))
                .andExpect(jsonPath("$.maskedPan", notNullValue()))
                .andExpect(jsonPath("$.maskedPan", not(pan)))   // never plaintext
                .andExpect(jsonPath("$.pan").doesNotExist())    // write-only
                .andExpect(jsonPath("$.createdAt", notNullValue()));
    }

    @Test
    void search_fullPan_findsRecord() throws Exception {
        String pan = "4012888888881881";
        var body = Map.of("cardholderName","Bob","pan", pan);

        mvc.perform(post("/api/cards")
                        .contentType("application/json")
                        .content(om.writeValueAsString(body)))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/cards/search").param("pan", pan))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].cardholderName", is("Bob")))
                .andExpect(jsonPath("$[0].maskedPan", endsWith("1881")));
    }

    @Test
    void search_last4_returnsMatches() throws Exception {
        String pan = "5555555555554444";
        var body = Map.of("cardholderName","Carol","pan", pan);

        mvc.perform(post("/api/cards")
                        .contentType("application/json")
                        .content(om.writeValueAsString(body)))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/cards/search").param("last4", "4444"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())))
                .andExpect(jsonPath("$[0].maskedPan", endsWith("4444")));
    }

    @Test
    void invalidPan_returns400() throws Exception {
        var body = Map.of("cardholderName","Eve","pan","4111111111111112"); // checksum off
        mvc.perform(post("/api/cards")
                        .contentType("application/json")
                        .content(om.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("Invalid PAN")));
    }
}
