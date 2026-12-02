package com.userpolicy.policy.service;

import com.userpolicy.user.model.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

@Validated
public interface PolicyService {

    public void setOrUpdateUserPolicy(@NotNull @Valid User user);

    public void refreshAllUsersPolicy();
}
