package com.userpolicy.user.service;

import com.userpolicy.AbstractMySqlIntegrationTest;
import com.userpolicy.common.exception.NotFoundException;
import com.userpolicy.policy.service.PolicyServiceImpl;
import com.userpolicy.rule.model.Rule;
import com.userpolicy.rule.repository.RuleRepository;
import com.userpolicy.rule.service.RuleServiceImpl;
import com.userpolicy.user.model.User;
import com.userpolicy.utils.TestUtils;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({UserServiceImpl.class, PolicyServiceImpl.class, RuleServiceImpl.class})
class UserServiceImplIT extends AbstractMySqlIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private RuleRepository ruleRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void createsUserAndRecalculatesPolicyOnUpdateTest() {
        final Rule rule = TestUtils.buildYoungerThanRule();
        rule.setId("service-it-younger-than-18");
        rule.setValue("18");
        ruleRepository.save(rule);

        final User user = TestUtils.buildUser();
        user.setName("service-it-upsert");
        user.setBirthDate(LocalDate.of(2010, 1, 1));
        userService.createOrUpdate(user);
        flushAndClear();

        final User createdUser = userService.findById(user.getName());
        assertNotNull(createdUser);
        assertTrue(createdUser.getPolicy().contains(rule.getId()));

        createdUser.setBirthDate(LocalDate.of(2000, 1, 1));
        createdUser.setEmailAddress("updated@example.com");
        userService.createOrUpdate(createdUser);
        flushAndClear();

        final User updatedUser = userService.findById(user.getName());
        assertNotNull(updatedUser);
        assertEquals("updated@example.com", updatedUser.getEmailAddress());
        assertFalse(updatedUser.getPolicy().contains(rule.getId()));
    }

    @Test
    void addsUsersAndListsThemTest() {
        final User firstUser = TestUtils.buildUser();
        firstUser.setName("service-it-first");
        final User secondUser = TestUtils.buildUser();
        secondUser.setName("service-it-second");

        final List<User> savedUsers = userService.addUsers(List.of(firstUser, secondUser));
        flushAndClear();

        assertEquals(List.of(firstUser.getName(), secondUser.getName()),
                savedUsers.stream().map(User::getName).toList());
        assertTrue(userService.findAll().containsAll(savedUsers));
    }

    @Test
    void deletesExistingUserTest() {
        final User user = TestUtils.buildUser();
        user.setName("service-it-delete");
        userService.createOrUpdate(user);
        flushAndClear();

        userService.deleteById(user.getName());
        flushAndClear();

        assertNull(userService.findById(user.getName()));
    }

    @Test
    void rejectsDeletingMissingUserTest() {
        assertThrows(NotFoundException.class, () -> userService.deleteById("service-it-missing"));
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
