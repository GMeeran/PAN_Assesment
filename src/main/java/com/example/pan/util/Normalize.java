package com.example.pan.util;

public class Normalize {
  public static String digitsOnly(String s) {
    return s == null ? "" : s.replaceAll("\\D", "");
  }
}