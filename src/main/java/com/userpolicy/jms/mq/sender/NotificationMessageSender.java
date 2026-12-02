package com.userpolicy.jms.mq.sender;

import com.userpolicy.jms.config.JmsConfig;
import com.userpolicy.jms.mq.enums.PolicyEventType;
import com.userpolicy.jms.mq.message.NotificationMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NotificationMessageSender {

    private final JmsTemplate jmsTemplate;

    public NotificationMessageSender(final JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public void sendNotification(final PolicyEventType refreshType) {
        final NotificationMessage message = new NotificationMessage(refreshType);

        jmsTemplate.convertAndSend(JmsConfig.QUEUE, message);

        log.debug("Message has been sent to QUEUE: {} with PolicyEventType: {}", JmsConfig.QUEUE, message.getPolicyEventType());
    }
}
