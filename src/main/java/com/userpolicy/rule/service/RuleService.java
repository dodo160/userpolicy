package com.userpolicy.rule.service;

import com.userpolicy.common.service.BasicService;
import com.userpolicy.rule.model.Rule;

import java.util.List;

public interface RuleService extends BasicService<Rule, String> {

    public List<Rule> addRules(List<Rule> rules);
}
