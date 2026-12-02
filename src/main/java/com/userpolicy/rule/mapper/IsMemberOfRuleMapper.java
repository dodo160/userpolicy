package com.userpolicy.rule.mapper;

import com.userpolicy.rule.dto.RuleDTO;
import com.userpolicy.rule.enums.RuleType;
import com.userpolicy.rule.model.IsMemberOfRule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper()
public interface IsMemberOfRuleMapper extends RuleMapper<IsMemberOfRule, RuleDTO> {

    @Override
    @Mapping(target = "emailDomainIs", ignore = true)
    @Mapping(target = "youngerThan", ignore = true)
    @Mapping(target = "isMemberOf.value", source = "value")
    RuleDTO toDto(IsMemberOfRule entity);

    @Override
    @Mapping(target = "value", source = "isMemberOf.value")
    IsMemberOfRule fromDto(RuleDTO dto);

    @Override
    default RuleType getRuleType() {
        return RuleType.IS_MEMBER_OF;
    }
}
