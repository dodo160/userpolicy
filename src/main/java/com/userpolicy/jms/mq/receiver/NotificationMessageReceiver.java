package com.userpolicy.jms.mq.receiver;

import com.userpolicy.jms.config.JmsConfig;
import com.userpolicy.jms.mq.message.NotificationMessage;
import com.userpolicy.policy.service.PolicyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NotificationMessageReceiver {

    private final PolicyService policyService;

    public NotificationMessageReceiver(PolicyService policyService) {
        this.policyService = policyService;
    }

    @JmsListener(destination = JmsConfig.QUEUE)
    public void receive(@Payload NotificationMessage notificationMessage,
                        @Headers MessageHeaders headers,
                        Message message) {

        policyService.refreshAllUsersPolicy();
        log.debug("Message has been received from QUEUE: {} with PolicyEventType: {} message: {}", JmsConfig.QUEUE, notificationMessage.getPolicyEventType(), notificationMessage);
    }
}
