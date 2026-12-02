package com.userpolicy.jms.config;

import com.userpolicy.jms.mq.enums.PolicyEventType;
import com.userpolicy.jms.mq.message.NotificationMessage;
import jakarta.jms.Message;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;
import org.apache.activemq.command.ActiveMQTextMessage;
import org.junit.jupiter.api.Test;
import org.springframework.jms.support.converter.MessageConverter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.*;

class JmsConfigTest {

    @Test
    void convertsNotificationToJsonTextAndBackTest() throws Exception {
        final MessageConverter converter = new JmsConfig().messageConverter();
        final Session session = mock(Session.class);
        when(session.createTextMessage(anyString())).thenAnswer(invocation -> {
            final ActiveMQTextMessage message = new ActiveMQTextMessage();
            message.setText(invocation.getArgument(0));
            return message;
        });
        final NotificationMessage notification = new NotificationMessage(PolicyEventType.RULE_DELETED);

        final Message message = converter.toMessage(notification, session);

        final TextMessage textMessage = assertInstanceOf(TextMessage.class, message);
        assertEquals(NotificationMessage.class.getName(), textMessage.getStringProperty("_type"));
        assertEquals(notification, converter.fromMessage(textMessage));
    }
}
