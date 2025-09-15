package com.example.pan;

import com.example.pan.util.Luhn;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LuhnTest {
    @Test
    void valid_examples_pass() {
        assertTrue(Luhn.valid("4111111111111111"));
        assertTrue(Luhn.valid("5555555555554444"));
    }
    @Test
    void invalid_examples_fail() {
        assertFalse(Luhn.valid("4111111111111112")); // checksum off
        assertFalse(Luhn.valid("12345678901"));      // too short
    }
}
