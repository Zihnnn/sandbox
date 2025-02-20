package com.saren.sandbox.helper;

import com.saren.sandbox.logging.annotation.LogMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ExceptionHelper {
  @LogMethod
  public void throwNullpointer() {
    String nullpointer = null;
    nullpointer.toString();
  }
}
