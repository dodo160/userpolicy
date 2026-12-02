package com.userpolicy.rule.mapper;

import com.userpolicy.rule.dto.RuleDTO;
import com.userpolicy.rule.enums.RuleType;
import com.userpolicy.rule.model.YoungerThanRule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper()
public interface YoungerThanRuleMapper extends RuleMapper<YoungerThanRule, RuleDTO> {

    @Override
    @Mapping(target = "isMemberOf", ignore = true)
    @Mapping(target = "emailDomainIs", ignore = true)
    @Mapping(target = "youngerThan.value", expression = "java(convertToIntegerValue(youngerThanRule))")
    RuleDTO toDto(YoungerThanRule entity);

    @Override
    @Mapping(target = "value", expression = "java(String.valueOf(dto.getYoungerThan().getValue()))")
    YoungerThanRule fromDto(RuleDTO dto);

    @Override
    default RuleType getRuleType() {
        return RuleType.YOUNGER_THAN;
    }
}
