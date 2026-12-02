package com.userpolicy.user.repository;

import com.userpolicy.AbstractMySqlIntegrationTest;
import com.userpolicy.user.model.User;
import com.userpolicy.utils.TestUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryIT extends AbstractMySqlIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void savesAndReadsUserTest() {
        final User user = TestUtils.buildUser();
        user.setName("repository-it-user");
        userRepository.save(user);
        entityManager.flush();
        entityManager.clear();

        assertEquals(user, userRepository.findById(user.getName()).orElseThrow());
    }

    @Test
    void findsUserWithPessimisticWriteLockTest() {
        final User user = TestUtils.buildUser();
        user.setName("repository-it-locked-user");
        userRepository.save(user);
        entityManager.flush();
        entityManager.clear();

        final User lockedUser = userRepository.findByIdForUpdate(user.getName()).orElseThrow();

        assertEquals(user, lockedUser);
        assertEquals(LockModeType.PESSIMISTIC_WRITE, entityManager.getLockMode(lockedUser));
    }

    @Test
    void findsMissingUserForUpdateTest() {
        assertTrue(userRepository.findByIdForUpdate("repository-it-missing-user").isEmpty());
    }
}
