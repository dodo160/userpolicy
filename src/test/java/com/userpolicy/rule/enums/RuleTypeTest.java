package com.userpolicy.rule.enums;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RuleTypeTest {

    @Test
    public void valuesTest() {
        final Set<String> names = Arrays.stream(RuleType.values())
                .map(RuleType::name)
                .collect(Collectors.toSet());

        assertEquals(Set.of("YOUNGER_THAN", "EMAIL_DOMAIN_IS", "IS_MEMBER_OF"), names);
    }
}
