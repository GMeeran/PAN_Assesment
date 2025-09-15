package com.example.pan.crypto;

import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
@Component
public class KeyManager {
  private final byte[] encKey; // AES-256
  private final byte[] macKey; // HMAC-SHA256

  public KeyManager(@Value("${crypto.master-key}") String propKey) {
    String b64 = (propKey != null && !propKey.isBlank())
        ? propKey
        : System.getenv("MASTER_KEY"); // fallback

    if (b64 == null || b64.isBlank())
      throw new IllegalStateException("Provide crypto.master-key in properties or MASTER_KEY env var (Base64 32 bytes).");
    String cleaned = b64
        .replace("\u200B","")  // zero-width space
        .replace("\u200E","")  // LRM
        .replace("\u200F","")  // RLM
        .replace("\"","")
        .replace("'","")
        .replaceAll("\\s","");
    byte[] master = Base64.getDecoder().decode(cleaned);
    try {
      this.encKey = Hkdf.deriveKey(master, "encKey", 32);
      this.macKey = Hkdf.deriveKey(master, "macKey", 32);
    } catch (Exception e) {
      throw new RuntimeException("Key derivation failed", e);
    }
  }
  public byte[] encKey() { return encKey; }
  public byte[] macKey() { return macKey; }
}