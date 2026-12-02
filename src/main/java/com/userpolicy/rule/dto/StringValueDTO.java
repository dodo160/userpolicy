package com.userpolicy.rule.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StringValueDTO {

    @NotBlank(message = "Missing rule value")
    private String value;
}
