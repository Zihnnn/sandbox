package com.saren.sandbox.helper;

import com.saren.sandbox.logging.annotation.LogMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EanHelper {
  @LogMethod
  public boolean isValidEan(String ean) {
    if (ean.length() != 13) {
      return false;
    }
    int[] digits = ean.chars().map(c -> c - 48).toArray();
    int modulus = 0;
    for (int i = 0; i < 12; i++) {
      modulus += digits[i] * (i % 2 == 0 ? 1 : 3);
    }
    return digits[12] == (((modulus+9)/10)*10 - modulus);
  }
}
