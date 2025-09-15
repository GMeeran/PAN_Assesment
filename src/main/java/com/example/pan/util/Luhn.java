package com.example.pan.util;

public class Luhn {
  public static boolean valid(String digits) {
    if (digits == null || digits.length() < 12 || digits.length() > 19 || !digits.matches("\\d+"))
      return false;
    int sum = 0; boolean dbl = false;
    for (int i = digits.length()-1; i>=0; i--) {
      int n = digits.charAt(i)-'0';
      if (dbl) { n *= 2; if (n>9) n-=9; }
      sum += n; dbl = !dbl;
    }
    return sum % 10 == 0;
  }
}
