package com.userpolicy.policy.service;

import com.userpolicy.AbstractMySqlIntegrationTest;
import com.userpolicy.rule.model.Rule;
import com.userpolicy.rule.repository.RuleRepository;
import com.userpolicy.rule.service.RuleServiceImpl;
import com.userpolicy.user.model.User;
import com.userpolicy.user.repository.UserRepository;
import com.userpolicy.utils.TestUtils;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({PolicyServiceImpl.class, RuleServiceImpl.class})
class PolicyServiceImplIT extends AbstractMySqlIntegrationTest {

    private static final String STALE_POLICY = "policy-it-stale";

    @Autowired
    private PolicyService policyService;

    @Autowired
    private RuleRepository ruleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void replacesUserPolicyWithMatchingRulesTest() {
        final Rule membershipRule = TestUtils.buildIsMemberOfRule();
        membershipRule.setId("policy-it-engineering");
        final Rule emailRule = TestUtils.buildEmailDomainIsRule();
        emailRule.setId("policy-it-other-domain");
        emailRule.setValue("other.example");
        ruleRepository.saveAll(List.of(membershipRule, emailRule));
        flushAndClear();

        final User user = TestUtils.buildUser();
        user.getPolicy().add(STALE_POLICY);

        policyService.setOrUpdateUserPolicy(user);

        assertTrue(user.getPolicy().contains(membershipRule.getId()));
        assertFalse(user.getPolicy().contains(emailRule.getId()));
        assertFalse(user.getPolicy().contains(STALE_POLICY));
    }

    @Test
    void refreshesAndPersistsPolicyForAllUsersTest() {
        final Rule rule = TestUtils.buildIsMemberOfRule();
        rule.setId("policy-it-refresh-engineering");
        ruleRepository.save(rule);

        final User matchingUser = TestUtils.buildUser();
        matchingUser.setName("policy-it-matching");
        matchingUser.getPolicy().add(STALE_POLICY);
        final User nonMatchingUser = TestUtils.buildUser();
        nonMatchingUser.setName("policy-it-non-matching");
        nonMatchingUser.setOrganizationUnit(new TreeSet<>(List.of("finance")));
        nonMatchingUser.getPolicy().add(rule.getId());
        userRepository.saveAll(List.of(matchingUser, nonMatchingUser));
        flushAndClear();

        policyService.refreshAllUsersPolicy();
        flushAndClear();

        final User refreshedMatchingUser = userRepository.findById(matchingUser.getName()).orElseThrow();
        final User refreshedNonMatchingUser = userRepository.findById(nonMatchingUser.getName()).orElseThrow();
        assertTrue(refreshedMatchingUser.getPolicy().contains(rule.getId()));
        assertFalse(refreshedMatchingUser.getPolicy().contains(STALE_POLICY));
        assertFalse(refreshedNonMatchingUser.getPolicy().contains(rule.getId()));
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
