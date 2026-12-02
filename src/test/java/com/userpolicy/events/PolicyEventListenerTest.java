package com.userpolicy.events;

import com.userpolicy.jms.mq.enums.PolicyEventType;
import com.userpolicy.jms.mq.sender.NotificationMessageSender;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@SpringJUnitConfig({PolicyEventListener.class, PolicyEventListenerTest.TransactionConfig.class})
class PolicyEventListenerTest {

    private final TransactionTemplate transactions = new TransactionTemplate(new TestTransactionManager());
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    @MockitoBean
    private NotificationMessageSender messageSender;

    @Test
    void sendsNotificationOnlyAfterCommitTest() {
        final PolicyEvent event = new PolicyEvent(PolicyEventType.RULE_CREATED_UPDATED, "updated-rule");

        transactions.executeWithoutResult(status -> {
            eventPublisher.publishEvent(event);
            verifyNoInteractions(messageSender);
        });

        verify(messageSender).sendNotification(PolicyEventType.RULE_CREATED_UPDATED);
    }

    @Test
    void skipsNotificationAfterRollbackTest() {
        final PolicyEvent event = new PolicyEvent(PolicyEventType.RULE_DELETED, "deleted-rule");

        transactions.executeWithoutResult(status -> {
            eventPublisher.publishEvent(event);
            status.setRollbackOnly();
        });

        verifyNoInteractions(messageSender);
    }

    @Test
    void skipsNotificationWithoutTransactionTest() {
        eventPublisher.publishEvent(new PolicyEvent(PolicyEventType.RULE_DELETED, "deleted-rule"));

        verifyNoInteractions(messageSender);
    }

    @EnableTransactionManagement
    static class TransactionConfig {
    }

    // Spring dispatches transaction callbacks without a database resource.
    private static class TestTransactionManager extends AbstractPlatformTransactionManager {

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
        }

        @Override
        protected void doCommit(DefaultTransactionStatus status) {
        }

        @Override
        protected void doRollback(DefaultTransactionStatus status) {
        }
    }
}
