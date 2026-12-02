package com.userpolicy.events;

import com.userpolicy.jms.mq.sender.NotificationMessageSender;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.validation.annotation.Validated;

@Slf4j
@Validated
@Component
public class PolicyEventListener {

    private final NotificationMessageSender messageSender;

    public PolicyEventListener(final NotificationMessageSender messageSender) {
        this.messageSender = messageSender;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePolicy(@NotNull @Valid final PolicyEvent event) {
        log.info("Rule change committed for ruleId={} eventType={}", event.ruleId(), event.policyEventType());
        messageSender.sendNotification(event.policyEventType());
    }
}
