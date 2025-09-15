package com.example.pan.service;

import com.example.pan.crypto.CryptoService;
import com.example.pan.dto.CardResponse;
import com.example.pan.entity.CardEntity;
import com.example.pan.repository.CardRepository;
import com.example.pan.util.Luhn;
import com.example.pan.util.Masking;
import com.example.pan.util.Normalize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CardService {
  private final CardRepository repo;
  private final CryptoService crypto;


  public CardService(CardRepository repo, CryptoService crypto) {
    this.repo = repo; this.crypto = crypto;
  }


  @Transactional
  public CardResponse create(String name, String rawPan) {
    String pan = Normalize.digitsOnly(rawPan);
    if (!Luhn.valid(pan)) throw new IllegalArgumentException("Invalid PAN");


    var enc = crypto.encryptPan(pan);
    String panHash = crypto.hmac(pan);
    String last4Hash = crypto.hmac(pan.substring(pan.length()-4));


    CardEntity e = new CardEntity();
    e.setCardholderName(name.trim());
    e.setIvB64(enc.ivB64());
    e.setCtB64(enc.ctB64()); // encrypted PAN
    e.setPanHash(panHash);
    e.setLast4Hash(last4Hash);
    repo.save(e);


    String masked = Masking.maskDefault(pan); // in-memory only
    return new CardResponse(e.getId(), e.getCardholderName(), masked, e.getCreatedAt());
  }


  @Transactional(readOnly = true)
  public List<CardResponse> searchByFullPan(String rawPan) {
    String pan = Normalize.digitsOnly(rawPan);
    if (!pan.matches("\\d{12,19}")) return List.of();
    return repo.findByPanHash(crypto.hmac(pan))
        .map(e -> {
          String plaintext = crypto.decryptPan(e.getIvB64(), e.getCtB64());
          return new CardResponse(e.getId(), e.getCardholderName(), Masking.maskDefault(plaintext), e.getCreatedAt());
        }).stream().toList();
  }


  @Transactional(readOnly = true)
  public List<CardResponse> searchByLast4(String last4) {
    String digits = Normalize.digitsOnly(last4);
    if (!digits.matches("\\d{4}")) return List.of();
    String h = crypto.hmac(digits);
    return repo.findByLast4Hash(h).stream().map(e -> {
      String plaintext = crypto.decryptPan(e.getIvB64(), e.getCtB64());
      return new CardResponse(e.getId(), e.getCardholderName(), Masking.maskDefault(plaintext), e.getCreatedAt());
    }).toList();
  }
}