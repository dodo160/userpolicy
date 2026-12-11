package com.userpolicy.rule.mapper;

import com.userpolicy.rule.dto.IntegerValueDTO;
import com.userpolicy.rule.dto.RuleDTO;
import com.userpolicy.rule.dto.StringValueDTO;
import com.userpolicy.rule.enums.RuleType;
import com.userpolicy.rule.model.EmailDomainIsRule;
import com.userpolicy.rule.model.IsMemberOfRule;
import com.userpolicy.rule.model.Rule;
import com.userpolicy.rule.model.YoungerThanRule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.Objects;

@Mapper(imports = {YoungerThanRule.class, EmailDomainIsRule.class, IsMemberOfRule.class, StringValueDTO.class, IntegerValueDTO.class})
public interface GlobalRuleMapper {

    @Mapping(target = "isMemberOf", expression = " java(entity instanceof IsMemberOfRule ? StringValueDTO.builder().value(entity.getValue()).build() : null)")
    @Mapping(target = "emailDomainIs", expression = "java(entity instanceof EmailDomainIsRule ? StringValueDTO.builder().value(entity.getValue()).build(): null)")
    @Mapping(target = "youngerThan", expression = "java(entity instanceof YoungerThanRule ? IntegerValueDTO.builder().value(convertToIntegerValue(entity.getValue())).build() : null)")
    RuleDTO toDto(Rule entity);

    default Rule fromDto(RuleDTO dto) {
        if (Objects.isNull(dto)) {
            return null;
        }

        final RuleType ruleType = dto.resolveRuleType();
        Rule rule;

        switch (ruleType) {
            case IS_MEMBER_OF:
                rule = new IsMemberOfRule();
                rule.setValue(dto.getIsMemberOf().getValue());
                break;
            case EMAIL_DOMAIN_IS:
                rule = new EmailDomainIsRule();
                rule.setValue(dto.getEmailDomainIs().getValue());
                break;
            case YOUNGER_THAN:
                rule = new YoungerThanRule();
                rule.setValue(String.valueOf(dto.getYoungerThan().getValue()));
                break;
            default:
                throw new IllegalStateException("Unsupported rule type: " + ruleType);
        }
        rule.setId(dto.getId());
        rule.setName(dto.getName());
        return rule;
    }

    default Integer convertToIntegerValue(final String stringValue) {
        try {
            return Integer.valueOf(stringValue);
        } catch (final NumberFormatException e) {
            throw new com.userpolicy.common.exception.NumberFormatException("Invalid integer value: " + stringValue);
        }
    }

    List<RuleDTO> toDtoList(List<Rule> list);

    List<Rule> fromDtoList(List<RuleDTO> list);
}
