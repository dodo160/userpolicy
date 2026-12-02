package com.userpolicy.rule.model;

import com.userpolicy.user.model.User;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("EMAIL_DOMAIN_IS")
public class EmailDomainIsRule extends Rule {

    private static final long serialVersionUID = -7420822181893321625L;

    @Override
    public boolean matches(final User user) {
        return user.getEmailAddress().endsWith("@" + getValue().toLowerCase());
    }

    @Override
    public String toString() {
        return "EmailDomainIsRule{} " + super.toString();
    }
}
