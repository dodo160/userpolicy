package com.userpolicy.rule.model;

import com.userpolicy.user.model.User;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("IS_MEMBER_OF")
public class IsMemberOfRule extends Rule {

    private static final long serialVersionUID = -8714483883170525188L;

    @Override
    public boolean matches(final User user) {
        return user.getOrganizationUnit().contains(getValue());
    }

    @Override
    public String toString() {
        return "IsMemberOfRule{} " + super.toString();
    }
}
