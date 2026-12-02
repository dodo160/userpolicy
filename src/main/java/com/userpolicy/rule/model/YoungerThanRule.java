package com.userpolicy.rule.model;

import com.userpolicy.user.model.User;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.Period;

@Entity
@DiscriminatorValue("YOUNGER_THAN")
public class YoungerThanRule extends Rule {

    private static final long serialVersionUID = 5406738046768458228L;

    @Override
    public boolean matches(final User user) {
        final int ageAtRegistration =
                Period.between(user.getBirthDate(), user.getRegisteredOn()).getYears();
        final int ageLimit = Integer.parseInt(getValue());
        return ageAtRegistration < ageLimit;
    }

    @Override
    public String toString() {
        return "YoungerThanRule{} " + super.toString();
    }
}
