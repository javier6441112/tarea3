package org.example.empresa.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TokenForm {
    @NotBlank
    private String token;
}
