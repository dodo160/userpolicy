package com.userpolicy.rule.service;

import com.userpolicy.common.exception.NotFoundException;
import com.userpolicy.events.PolicyEvent;
import com.userpolicy.jms.mq.enums.PolicyEventType;
import com.userpolicy.rule.model.Rule;
import com.userpolicy.rule.repository.RuleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class RuleServiceImpl implements RuleService {

    private final RuleRepository ruleRepository;
    private final ApplicationEventPublisher eventPublisher;

    public RuleServiceImpl(final RuleRepository ruleRepository, final ApplicationEventPublisher eventPublisher) {
        this.ruleRepository = ruleRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rule> findAll() {
        final List<Rule> rules = new ArrayList<>();
        ruleRepository.findAll().forEach(rules::add);
        return rules;
    }

    @Override
    @Transactional(readOnly = true)
    public Rule findById(final String id) {
        return ruleRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Rule createOrUpdate(final Rule entity) {
        final Rule rule = ruleRepository.save(entity);
        log.debug("Rule create requested for ruleId={}", rule.getId());
        eventPublisher.publishEvent(new PolicyEvent(PolicyEventType.RULE_CREATED_UPDATED, rule.getId()));
        return rule;
    }

    @Override
    @Transactional
    public void deleteById(final String id) {
        log.debug("Rule delete requested for ruleId={}", id);
        final Rule rule = ruleRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Rule not found"));
        ruleRepository.delete(rule);
        eventPublisher.publishEvent(new PolicyEvent(PolicyEventType.RULE_DELETED, id));
    }

    @Override
    @Transactional
    public List<Rule> addRules(final List<Rule> rules) {
        final List<Rule> result = new ArrayList<>();
        for (final Rule entity : rules) {
            final Rule rule = ruleRepository.save(entity);
            result.add(rule);
            log.debug("Rule create requested for ruleId={}", rule.getId());
        }
        eventPublisher.publishEvent(new PolicyEvent(PolicyEventType.RULE_CREATED_UPDATED, "Batch create"));
        return result;
    }
}
