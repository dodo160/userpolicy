package com.userpolicy.jms.mq.receiver;

import com.userpolicy.jms.mq.enums.PolicyEventType;
import com.userpolicy.jms.mq.message.NotificationMessage;
import com.userpolicy.policy.service.PolicyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.messaging.support.GenericMessage;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class NotificationMessageReceiverTest {

    private final PolicyService policyService = mock(PolicyService.class);
    private final NotificationMessageReceiver receiver = new NotificationMessageReceiver(policyService);

    @ParameterizedTest
    @EnumSource(PolicyEventType.class)
    void refreshesUserPoliciesTest(PolicyEventType eventType) {
        final NotificationMessage notification = new NotificationMessage(eventType);
        final GenericMessage<NotificationMessage> message = new GenericMessage<>(notification);

        receiver.receive(notification, message.getHeaders(), message);

        verify(policyService).refreshAllUsersPolicy();
    }

    @Test
    void propagatesPolicyRefreshFailureTest() {
        final NotificationMessage notification = new NotificationMessage(PolicyEventType.RULE_DELETED);
        final GenericMessage<NotificationMessage> message = new GenericMessage<>(notification);
        final IllegalStateException failure = new IllegalStateException("Policy refresh failed");
        doThrow(failure).when(policyService).refreshAllUsersPolicy();

        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> receiver.receive(notification, message.getHeaders(), message)));
    }
}
