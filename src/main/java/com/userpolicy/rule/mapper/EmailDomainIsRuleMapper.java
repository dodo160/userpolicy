package com.userpolicy.rule.mapper;

import com.userpolicy.rule.dto.RuleDTO;
import com.userpolicy.rule.enums.RuleType;
import com.userpolicy.rule.model.EmailDomainIsRule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper()
public interface EmailDomainIsRuleMapper extends RuleMapper<EmailDomainIsRule, RuleDTO> {

    @Override
    @Mapping(target = "isMemberOf", ignore = true)
    @Mapping(target = "youngerThan", ignore = true)
    @Mapping(target = "emailDomainIs.value", source = "value")
    RuleDTO toDto(EmailDomainIsRule entity);

    @Override
    @Mapping(target = "value", source = "emailDomainIs.value")
    EmailDomainIsRule fromDto(RuleDTO dto);

    @Override
    default RuleType getRuleType() {
        return RuleType.EMAIL_DOMAIN_IS;
    }
}
