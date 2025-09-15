package com.example.pan.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CardCreateRequest {
  @NotBlank
  private String cardholderName;


  // write-only to avoid echoes/logging
  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  @NotBlank
  private String pan;
}
