package com.example.pan.crypto;

import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class Hkdf {
  private Hkdf() {}
  private static byte[] doMac(byte[] key, byte[] data) throws Exception {
    Mac mac = Mac.getInstance("HmacSHA256");
    mac.init(new SecretKeySpec(key, "HmacSHA256"));
    return mac.doFinal(data);
  }
  public static byte[] hkdfExpand(byte[] prk, String info, int len) throws Exception {
    Mac mac = Mac.getInstance("HmacSHA256");
    mac.init(new SecretKeySpec(prk, "HmacSHA256"));
    byte[] t = new byte[0];
    byte[] okm = new byte[len];
    int pos = 0, i = 1;
    while (pos < len) {
      mac.reset();
      mac.update(t);
      mac.update(info.getBytes(StandardCharsets.UTF_8));
      mac.update((byte) i);
      t = mac.doFinal();
      int copy = Math.min(t.length, len - pos);
      System.arraycopy(t, 0, okm, pos, copy);
      pos += copy; i++;
    }
    return okm;
  }
  public static byte[] hkdfExtract(byte[] salt, byte[] ikm) throws Exception {
    return doMac(salt, ikm);
  }
  public static byte[] deriveKey(byte[] master, String info, int len) throws Exception {
    byte[] prk = hkdfExtract(new byte[32], master);
    return hkdfExpand(prk, info, len);
  }
}
