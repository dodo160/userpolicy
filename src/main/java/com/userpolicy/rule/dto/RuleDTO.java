package com.userpolicy.rule.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.userpolicy.common.exception.IllegalJsonException;
import com.userpolicy.rule.enums.RuleType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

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
        final Map<RuleType, Supplier<?>> ruleTypeSupplierMap = Map.of(RuleType.YOUNGER_THAN, () -> getYoungerThan(),
                RuleType.IS_MEMBER_OF, () -> getIsMemberOf(), RuleType.EMAIL_DOMAIN_IS, () -> getEmailDomainIs());

        int count = 0;
        RuleType ruleType = null;

        for(Map.Entry<RuleType, Supplier<?>> entry :  ruleTypeSupplierMap.entrySet()){
            if(Objects.nonNull(entry.getValue().get())){
                ruleType = entry.getKey();
                count++;
            }
        }
        if (count != 1) {
            throw new IllegalJsonException("Exactly one of youngerThan, emailDomainIs, or isMemberOf must be provided.");
        }
        return ruleType;
    }
}
