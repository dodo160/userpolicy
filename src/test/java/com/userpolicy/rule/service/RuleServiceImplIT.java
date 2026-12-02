package com.userpolicy.rule.service;

import com.userpolicy.AbstractMySqlIntegrationTest;
import com.userpolicy.common.exception.NotFoundException;
import com.userpolicy.rule.model.Rule;
import com.userpolicy.utils.TestUtils;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(RuleServiceImpl.class)
class RuleServiceImplIT extends AbstractMySqlIntegrationTest {

    @Autowired
    private RuleService ruleService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void createsAndUpdatesRuleTest() {
        final Rule rule = TestUtils.buildYoungerThanRule();
        rule.setId("service-it-rule-upsert");
        assertEquals(rule, ruleService.createOrUpdate(rule));
        flushAndClear();

        assertEquals(rule, ruleService.findById(rule.getId()));

        rule.setValue("21");
        assertEquals(rule, ruleService.createOrUpdate(rule));
        flushAndClear();

        assertEquals(rule, ruleService.findById(rule.getId()));
    }

    @Test
    void addsRulesAndListsThemTest() {
        final Rule firstRule = TestUtils.buildEmailDomainIsRule();
        firstRule.setId("service-it-rule-first");
        final Rule secondRule = TestUtils.buildIsMemberOfRule();
        secondRule.setId("service-it-rule-second");
        final List<Rule> rules = List.of(firstRule, secondRule);

        assertEquals(rules, ruleService.addRules(rules));
        flushAndClear();

        assertTrue(ruleService.findAll().containsAll(rules));
    }

    @Test
    void deletesExistingRuleTest() {
        final Rule rule = TestUtils.buildYoungerThanRule();
        rule.setId("service-it-rule-delete");
        ruleService.createOrUpdate(rule);
        flushAndClear();
        assertEquals(rule, ruleService.findById(rule.getId()));

        ruleService.deleteById(rule.getId());
        flushAndClear();

        assertNull(ruleService.findById(rule.getId()));
    }

    @Test
    void rejectsDeletingMissingRuleTest() {
        assertThrows(NotFoundException.class, () -> ruleService.deleteById("service-it-rule-missing"));
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
