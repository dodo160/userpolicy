package com.userpolicy.rule.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.userpolicy.common.exception.IllegalJsonException;
import com.userpolicy.rule.enums.RuleType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RuleDTO {

    @NotBlank(message = "Missing rule id")
    private String id;
    @NotBlank(message = "Missing rule name")
    private String name;
    @Valid
    private IntegerValueDTO youngerThan;
    @Valid
    private StringValueDTO isMemberOf;
    @Valid
    private StringValueDTO emailDomainIs;

    public RuleType resolveRuleType() {
        final int count = (youngerThan == null ? 0 : 1)
                + (emailDomainIs == null ? 0 : 1)
                + (isMemberOf == null ? 0 : 1);
        if (count != 1) {
            throw new IllegalJsonException("Exactly one of youngerThan, emailDomainIs, or isMemberOf must be provided.");
        }
        if (youngerThan != null) {
            return RuleType.YOUNGER_THAN;
        }
        return emailDomainIs != null ? RuleType.EMAIL_DOMAIN_IS : RuleType.IS_MEMBER_OF;
    }

}
