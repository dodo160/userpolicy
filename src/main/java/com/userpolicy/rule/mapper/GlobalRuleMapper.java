package com.userpolicy.rule.mapper;

import com.userpolicy.rule.dto.IntegerValueDTO;
import com.userpolicy.rule.dto.RuleDTO;
import com.userpolicy.rule.dto.StringValueDTO;
import com.userpolicy.rule.model.EmailDomainIsRule;
import com.userpolicy.rule.model.IsMemberOfRule;
import com.userpolicy.rule.model.Rule;
import com.userpolicy.rule.model.YoungerThanRule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(imports = {YoungerThanRule.class, EmailDomainIsRule.class, IsMemberOfRule.class, StringValueDTO.class, IntegerValueDTO.class})
public interface GlobalRuleMapper extends RuleMapper<Rule, RuleDTO> {

    @Override
    @Mapping(target = "isMemberOf", expression = " java(entity instanceof IsMemberOfRule ? StringValueDTO.builder().value(entity.getValue()).build() : null)")
    @Mapping(target = "emailDomainIs", expression = "java(entity instanceof EmailDomainIsRule ? StringValueDTO.builder().value(entity.getValue()).build(): null)")
    @Mapping(target = "youngerThan", expression = "java(entity instanceof YoungerThanRule ? IntegerValueDTO.builder().value(convertToIntegerValue(entity)).build() : null)")
    RuleDTO toDto(Rule entity);

    @Override
    @Mapping(target = "value", expression = "java(validateAndGetValue(dto))")
    Rule fromDto(RuleDTO dto);

    default String validateAndGetValue(final RuleDTO ruleDTO) {
        return switch (ruleDTO.resolveRuleType()) {
            case YOUNGER_THAN -> String.valueOf(ruleDTO.getYoungerThan().getValue());
            case EMAIL_DOMAIN_IS -> ruleDTO.getEmailDomainIs().getValue();
            case IS_MEMBER_OF -> ruleDTO.getIsMemberOf().getValue();
        };
    }
}
