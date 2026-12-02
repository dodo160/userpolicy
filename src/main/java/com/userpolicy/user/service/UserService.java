package com.userpolicy.user.service;

import com.userpolicy.common.service.BasicService;
import com.userpolicy.user.model.User;

import java.util.List;

public interface UserService extends BasicService<User, String> {

    public List<User> addUsers(List<User> users);
}
