package com.example.pan.crypto;

import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

@Service
public class CryptoService {
  private static final SecureRandom RNG = new SecureRandom();
  private final KeyManager keys;
  public CryptoService(KeyManager keys) { this.keys = keys; }


  public record EncResult(String ivB64, String ctB64) {}


  public EncResult encryptPan(String normalizedPan) {
    try {
      byte[] iv = new byte[12]; RNG.nextBytes(iv);
      Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
      c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(keys.encKey(), "AES"), new GCMParameterSpec(128, iv));
      byte[] out = c.doFinal(normalizedPan.getBytes());
      return new EncResult(Base64.getEncoder().encodeToString(iv), Base64.getEncoder().encodeToString(out));
    } catch (Exception e) { throw new RuntimeException("Encrypt failed", e); }
  }


  public String decryptPan(String ivB64, String ctB64) {
    try {
      byte[] iv = Base64.getDecoder().decode(ivB64);
      byte[] ct = Base64.getDecoder().decode(ctB64);
      Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
      c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(keys.encKey(), "AES"), new GCMParameterSpec(128, iv));
      byte[] pt = c.doFinal(ct);
      return new String(pt);
    } catch (Exception e) { throw new RuntimeException("Decrypt failed", e); }
  }


  public String hmac(String data) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(keys.macKey(), "HmacSHA256"));
      return Base64.getEncoder().encodeToString(mac.doFinal(data.getBytes()));
    } catch (Exception e) { throw new RuntimeException("HMAC failed", e); }
  }
}
