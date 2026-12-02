package com.userpolicy.rule.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IntegerValueDTO {

    @NotNull(message = "Missing rule value")
    private Integer value;
}
