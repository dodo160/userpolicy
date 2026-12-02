package com.userpolicy.rule.mapper;

import com.userpolicy.rule.dto.RuleDTO;
import com.userpolicy.rule.model.EmailDomainIsRule;
import com.userpolicy.utils.TestUtils;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EmailDomainIsRuleMapperTest {

    private final EmailDomainIsRuleMapper ruleMapper = Mappers.getMapper(EmailDomainIsRuleMapper.class);

    private static void assertDtoMatchesRule(final EmailDomainIsRule rule, final RuleDTO ruleDTO) {
        assertNotNull(ruleDTO);
        assertEquals(rule.getId(), ruleDTO.getId());
        assertEquals(rule.getName(), ruleDTO.getName());
        assertNotNull(ruleDTO.getEmailDomainIs());
        assertEquals(rule.getValue(), ruleDTO.getEmailDomainIs().getValue());
        assertNull(ruleDTO.getIsMemberOf());
        assertNull(ruleDTO.getYoungerThan());
    }

    @Test
    public void toDtoTest() {
        final EmailDomainIsRule rule = TestUtils.buildEmailDomainIsRule();

        assertDtoMatchesRule(rule, ruleMapper.toDto(rule));
    }

    @Test
    public void fromDtoTest() {
        final RuleDTO ruleDTO = TestUtils.buildEmailDomainIsRuleDTO();

        assertEquals(TestUtils.buildEmailDomainIsRule(), ruleMapper.fromDto(ruleDTO));
    }

    @Test
    public void toDtoListTest() {
        final EmailDomainIsRule firstRule = TestUtils.buildEmailDomainIsRule();
        final EmailDomainIsRule secondRule = TestUtils.buildEmailDomainIsRule();
        secondRule.setId("second-rule");

        final List<RuleDTO> ruleDTOs = ruleMapper.toDtoList(List.of(firstRule, secondRule));

        assertNotNull(ruleDTOs);
        assertEquals(2, ruleDTOs.size());
        assertDtoMatchesRule(firstRule, ruleDTOs.get(0));
        assertDtoMatchesRule(secondRule, ruleDTOs.get(1));
    }

    @Test
    public void fromDtoListTest() {
        final RuleDTO firstRuleDTO = TestUtils.buildEmailDomainIsRuleDTO();
        final RuleDTO secondRuleDTO = TestUtils.buildEmailDomainIsRuleDTO();
        secondRuleDTO.setId("second-rule");
        final EmailDomainIsRule firstRule = TestUtils.buildEmailDomainIsRule();
        final EmailDomainIsRule secondRule = TestUtils.buildEmailDomainIsRule();
        secondRule.setId("second-rule");

        assertEquals(List.of(firstRule, secondRule), ruleMapper.fromDtoList(List.of(firstRuleDTO, secondRuleDTO)));
    }
}
