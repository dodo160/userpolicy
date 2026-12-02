package com.userpolicy.jms.mq.message;

import com.userpolicy.jms.mq.enums.PolicyEventType;

import java.io.Serializable;
import java.util.Objects;

public class NotificationMessage implements Serializable {

    private PolicyEventType policyEventType;

    public NotificationMessage(final PolicyEventType policyEventType) {
        this.policyEventType = policyEventType;
    }

    public PolicyEventType getPolicyEventType() {
        return policyEventType;
    }

    public void setPolicyEventType(final PolicyEventType policyEventType) {
        this.policyEventType = policyEventType;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        NotificationMessage that = (NotificationMessage) o;
        return policyEventType == that.policyEventType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(policyEventType);
    }

    @Override
    public String toString() {
        return "NotificationMessage{" +
                "policyEventType=" + policyEventType +
                '}';
    }
}
