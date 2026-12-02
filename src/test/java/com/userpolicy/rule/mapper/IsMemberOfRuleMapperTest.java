package com.userpolicy.rule.mapper;

import com.userpolicy.rule.dto.RuleDTO;
import com.userpolicy.rule.model.IsMemberOfRule;
import com.userpolicy.utils.TestUtils;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class IsMemberOfRuleMapperTest {

    private final IsMemberOfRuleMapper ruleMapper = Mappers.getMapper(IsMemberOfRuleMapper.class);

    private static void assertDtoMatchesRule(final IsMemberOfRule rule, final RuleDTO ruleDTO) {
        assertNotNull(ruleDTO);
        assertEquals(rule.getId(), ruleDTO.getId());
        assertEquals(rule.getName(), ruleDTO.getName());
        assertNotNull(ruleDTO.getIsMemberOf());
        assertEquals(rule.getValue(), ruleDTO.getIsMemberOf().getValue());
        assertNull(ruleDTO.getEmailDomainIs());
        assertNull(ruleDTO.getYoungerThan());
    }

    @Test
    public void toDtoTest() {
        final IsMemberOfRule rule = TestUtils.buildIsMemberOfRule();

        assertDtoMatchesRule(rule, ruleMapper.toDto(rule));
    }

    @Test
    public void fromDtoTest() {
        final RuleDTO ruleDTO = TestUtils.buildIsMemberOfRuleDTO();

        assertEquals(TestUtils.buildIsMemberOfRule(), ruleMapper.fromDto(ruleDTO));
    }

    @Test
    public void toDtoListTest() {
        final IsMemberOfRule firstRule = TestUtils.buildIsMemberOfRule();
        final IsMemberOfRule secondRule = TestUtils.buildIsMemberOfRule();
        secondRule.setId("second-rule");

        final List<RuleDTO> ruleDTOs = ruleMapper.toDtoList(List.of(firstRule, secondRule));

        assertNotNull(ruleDTOs);
        assertEquals(2, ruleDTOs.size());
        assertDtoMatchesRule(firstRule, ruleDTOs.get(0));
        assertDtoMatchesRule(secondRule, ruleDTOs.get(1));
    }

    @Test
    public void fromDtoListTest() {
        final RuleDTO firstRuleDTO = TestUtils.buildIsMemberOfRuleDTO();
        final RuleDTO secondRuleDTO = TestUtils.buildIsMemberOfRuleDTO();
        secondRuleDTO.setId("second-rule");
        final IsMemberOfRule firstRule = TestUtils.buildIsMemberOfRule();
        final IsMemberOfRule secondRule = TestUtils.buildIsMemberOfRule();
        secondRule.setId("second-rule");

        assertEquals(List.of(firstRule, secondRule), ruleMapper.fromDtoList(List.of(firstRuleDTO, secondRuleDTO)));
    }
}
