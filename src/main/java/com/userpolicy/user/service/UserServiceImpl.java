package com.userpolicy.user.service;

import com.userpolicy.common.exception.NotFoundException;
import com.userpolicy.policy.service.PolicyService;
import com.userpolicy.user.model.User;
import com.userpolicy.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository repository;
    private final PolicyService policyService;

    public UserServiceImpl(final UserRepository repository, final PolicyService policyService) {
        this.repository = repository;
        this.policyService = policyService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        final List<User> users = new ArrayList<>();
        repository.findAll().forEach(users::add);
        return users;
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(final String id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public User createOrUpdate(final User entity) {
        repository.findByIdForUpdate(entity.getName());
        policyService.setOrUpdateUserPolicy(entity);
        final User user = repository.save(entity);
        log.debug("User create requested for name={}", user.getName());
        return user;
    }

    @Override
    @Transactional
    public void deleteById(final String id) {
        log.debug("User delete requested for name={}", id);
        final User user = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
        repository.delete(user);
    }

    @Override
    @Transactional
    public List<User> addUsers(final List<User> users) {
        final List<User> result = new ArrayList<>();
        for (final User user : users) {
            result.add(createOrUpdate(user));
        }
        return result;
    }
}
