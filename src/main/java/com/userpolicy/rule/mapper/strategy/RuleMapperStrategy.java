package com.userpolicy.rule.mapper.strategy;


import com.userpolicy.rule.enums.RuleType;
import com.userpolicy.rule.mapper.RuleMapper;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class RuleMapperStrategy {

    private final Map<RuleType, RuleMapper> ruleMappers = new HashMap<>();

    public RuleMapperStrategy(final Set<RuleMapper> ruleMappers) {
        this.ruleMappers.putAll(ruleMappers.stream().collect(Collectors.toMap(RuleMapper::getRuleType, Function.identity())));
    }

    public RuleMapper getRuleMapper(final RuleType ruleType) {
        return ruleMappers.get(ruleType);
    }
}
