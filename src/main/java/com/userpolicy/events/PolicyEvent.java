package com.userpolicy.events;

import com.userpolicy.jms.mq.enums.PolicyEventType;
import jakarta.validation.constraints.NotNull;

public record PolicyEvent(@NotNull PolicyEventType policyEventType, @NotNull String ruleId) {
}
