package com.userpolicy.rule.mapper;

import com.userpolicy.rule.dto.RuleDTO;
import com.userpolicy.rule.model.YoungerThanRule;
import com.userpolicy.utils.TestUtils;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class YoungerThanRuleMapperTest {

    private final YoungerThanRuleMapper ruleMapper = Mappers.getMapper(YoungerThanRuleMapper.class);

    private static void assertDtoMatchesRule(final YoungerThanRule rule, final RuleDTO ruleDTO) {
        assertNotNull(ruleDTO);
        assertEquals(rule.getId(), ruleDTO.getId());
        assertEquals(rule.getName(), ruleDTO.getName());
        assertNotNull(ruleDTO.getYoungerThan());
        assertEquals(Integer.valueOf(rule.getValue()), ruleDTO.getYoungerThan().getValue());
        assertNull(ruleDTO.getEmailDomainIs());
        assertNull(ruleDTO.getIsMemberOf());
    }

    @Test
    public void toDtoTest() {
        final YoungerThanRule rule = TestUtils.buildYoungerThanRule();

        assertDtoMatchesRule(rule, ruleMapper.toDto(rule));
    }

    @Test
    public void fromDtoTest() {
        final RuleDTO ruleDTO = TestUtils.buildYoungerThanRuleDTO();

        assertEquals(TestUtils.buildYoungerThanRule(), ruleMapper.fromDto(ruleDTO));
    }

    @Test
    public void toDtoListTest() {
        final YoungerThanRule firstRule = TestUtils.buildYoungerThanRule();
        final YoungerThanRule secondRule = TestUtils.buildYoungerThanRule();
        secondRule.setId("second-rule");

        final List<RuleDTO> ruleDTOs = ruleMapper.toDtoList(List.of(firstRule, secondRule));

        assertNotNull(ruleDTOs);
        assertEquals(2, ruleDTOs.size());
        assertDtoMatchesRule(firstRule, ruleDTOs.get(0));
        assertDtoMatchesRule(secondRule, ruleDTOs.get(1));
    }

    @Test
    public void fromDtoListTest() {
        final RuleDTO firstRuleDTO = TestUtils.buildYoungerThanRuleDTO();
        final RuleDTO secondRuleDTO = TestUtils.buildYoungerThanRuleDTO();
        secondRuleDTO.setId("second-rule");
        final YoungerThanRule firstRule = TestUtils.buildYoungerThanRule();
        final YoungerThanRule secondRule = TestUtils.buildYoungerThanRule();
        secondRule.setId("second-rule");

        assertEquals(List.of(firstRule, secondRule), ruleMapper.fromDtoList(List.of(firstRuleDTO, secondRuleDTO)));
    }
}
