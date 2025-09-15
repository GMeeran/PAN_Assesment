package com.example.pan.util;

public class Masking {
  /** Default masking: show first 6 and last 4, mask the middle with '*' */
  public static String maskDefault(String pan) {
    if (pan == null || pan.length() < 10) return "****";
    int first = Math.min(6, Math.max(0, pan.length() - 4));
    String first6 = pan.substring(0, first);
    String last4 = pan.substring(pan.length()-4);
    int masked = Math.max(0, pan.length() - (first6.length() + last4.length()));
    String mid = "*".repeat(masked);
    String raw = first6 + mid + last4;
// group in 4s for display
    return raw.replaceAll("(.{4})(?=.)", "$1 ").trim();
  }
}
