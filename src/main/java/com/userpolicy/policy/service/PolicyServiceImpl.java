package com.userpolicy.policy.service;

import com.userpolicy.rule.model.Rule;
import com.userpolicy.rule.service.RuleService;
import com.userpolicy.user.model.User;
import com.userpolicy.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

@Slf4j
@Service
public class PolicyServiceImpl implements PolicyService {

    private final UserRepository userRepository;
    private final RuleService ruleService;

    public PolicyServiceImpl(final UserRepository userRepository, final RuleService ruleService) {
        this.userRepository = userRepository;
        this.ruleService = ruleService;
    }

    @Override
    @Transactional
    public void setOrUpdateUserPolicy(final User user) {
        log.debug("Started setting or updating policies for user: {}", user.getName());
        user.setPolicy(new TreeSet<>());
        final List<Rule> rules = ruleService.findAll();
        for (final Rule rule : rules) {
            if (rule.matches(user)) {
                user.getPolicy().add(rule.getId());
            }
        }
        log.debug("Completed policy evaluation for user: {}", user.getName());
    }

    @Override
    @Transactional
    public void refreshAllUsersPolicy() {
        log.debug("Completed refreshing policies for all users");
        final List<User> users = new ArrayList<>();
        userRepository.findAll().forEach(users::add);
        final List<Rule> rules = ruleService.findAll();
        for (final User user : users) {
            user.setPolicy(new TreeSet<>());
            for (final Rule rule : rules) {
                if (rule.matches(user)) {
                    user.getPolicy().add(rule.getId());
                }
            }
        }
        log.debug("Completed policy refresh for {} users", users.size());
    }
}
