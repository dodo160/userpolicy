package com.userpolicy.jms.mq.sender;

import com.userpolicy.jms.config.JmsConfig;
import com.userpolicy.jms.mq.enums.PolicyEventType;
import com.userpolicy.jms.mq.message.NotificationMessage;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.jms.core.JmsTemplate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NotificationMessageSenderTest {

    private final JmsTemplate jmsTemplate = mock(JmsTemplate.class);
    private final NotificationMessageSender sender = new NotificationMessageSender(jmsTemplate);

    @ParameterizedTest
    @EnumSource(PolicyEventType.class)
    void sendsNotificationToRefreshQueueTest(PolicyEventType eventType) {
        sender.sendNotification(eventType);

        verify(jmsTemplate).convertAndSend(JmsConfig.QUEUE, new NotificationMessage(eventType));
    }
}
