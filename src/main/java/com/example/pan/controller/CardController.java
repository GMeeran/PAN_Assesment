package com.example.pan.controller;

import com.example.pan.dto.CardCreateRequest;
import com.example.pan.dto.CardResponse;
import com.example.pan.service.CardService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cards")
public class CardController {
  private final CardService svc;
  public CardController(CardService svc) { this.svc = svc; }


  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CardResponse create(@Valid @RequestBody CardCreateRequest req) {
    return svc.create(req.getCardholderName(), req.getPan());
  }


  // /api/cards/search?pan=... OR ?last4=....
  @GetMapping("/search")
  public List<CardResponse> search(
      @RequestParam(value="pan", required=false) String pan,
      @RequestParam(value="last4", required=false) String last4) {
    if (pan != null && !pan.isBlank()) return svc.searchByFullPan(pan);
    if (last4 != null && !last4.isBlank()) return svc.searchByLast4(last4);
    return List.of();
  }
}
