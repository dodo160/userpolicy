package com.userpolicy.rule.repository;

import com.userpolicy.AbstractMySqlIntegrationTest;
import com.userpolicy.rule.model.Rule;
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
class RuleRepositoryIT extends AbstractMySqlIntegrationTest {

    @Autowired
    private RuleRepository ruleRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void savesAndReadsRuleTest() {
        final Rule rule = TestUtils.buildYoungerThanRule();
        rule.setId("repository-it-rule");
        ruleRepository.save(rule);
        entityManager.flush();
        entityManager.clear();

        assertEquals(rule, ruleRepository.findById(rule.getId()).orElseThrow());
    }

    @Test
    void findsRuleWithPessimisticWriteLockTest() {
        final Rule rule = TestUtils.buildYoungerThanRule();
        rule.setId("repository-it-locked-rule");
        ruleRepository.save(rule);
        entityManager.flush();
        entityManager.clear();

        final Rule lockedRule = ruleRepository.findByIdForUpdate(rule.getId()).orElseThrow();

        assertEquals(rule, lockedRule);
        assertEquals(LockModeType.PESSIMISTIC_WRITE, entityManager.getLockMode(lockedRule));
    }

    @Test
    void findsMissingRuleForUpdateTest() {
        assertTrue(ruleRepository.findByIdForUpdate("repository-it-missing-rule").isEmpty());
    }
}
