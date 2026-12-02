package com.userpolicy.rule.mapper;

import com.userpolicy.common.exception.IllegalJsonException;
import com.userpolicy.rule.dto.RuleDTO;
import com.userpolicy.rule.model.Rule;
import com.userpolicy.utils.TestUtils;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GlobalRuleMapperTest {

    private final GlobalRuleMapper ruleMapper = Mappers.getMapper(GlobalRuleMapper.class);

    private static void assertRuleIdentity(final Rule rule, final RuleDTO ruleDTO) {
        assertNotNull(rule);
        assertNotNull(ruleDTO);
        assertEquals(rule.getId(), ruleDTO.getId());
        assertEquals(rule.getName(), ruleDTO.getName());
    }

    @Test
    public void toDtoTest() {
        final Rule rule = TestUtils.buildYoungerThanRule();

        final RuleDTO ruleDTO = ruleMapper.toDto(rule);

        assertRuleIdentity(rule, ruleDTO);
        assertEquals(18, ruleDTO.getYoungerThan().getValue());
        assertNull(ruleDTO.getIsMemberOf());
        assertNull(ruleDTO.getEmailDomainIs());
    }

    @Test
    public void toDtoListTest() {
        final Rule emailRule = TestUtils.buildEmailDomainIsRule();
        final Rule membershipRule = TestUtils.buildIsMemberOfRule();

        final List<RuleDTO> ruleDTOs = ruleMapper.toDtoList(List.of(emailRule, membershipRule));

        assertNotNull(ruleDTOs);
        assertEquals(2, ruleDTOs.size());
        assertRuleIdentity(emailRule, ruleDTOs.get(0));
        assertEquals(emailRule.getValue(), ruleDTOs.get(0).getEmailDomainIs().getValue());
        assertNull(ruleDTOs.get(0).getIsMemberOf());
        assertNull(ruleDTOs.get(0).getYoungerThan());
        assertRuleIdentity(membershipRule, ruleDTOs.get(1));
        assertEquals(membershipRule.getValue(), ruleDTOs.get(1).getIsMemberOf().getValue());
        assertNull(ruleDTOs.get(1).getEmailDomainIs());
        assertNull(ruleDTOs.get(1).getYoungerThan());
    }

    @Test
    public void fromDtoTest() {
        final RuleDTO ruleDTO = TestUtils.buildYoungerThanRuleDTO();

        final Rule rule = ruleMapper.fromDto(ruleDTO);

        assertRuleIdentity(rule, ruleDTO);
        assertEquals("18", rule.getValue());
    }

    @Test
    public void fromDtoListTest() {
        final RuleDTO emailRuleDTO = TestUtils.buildEmailDomainIsRuleDTO();
        final RuleDTO membershipRuleDTO = TestUtils.buildIsMemberOfRuleDTO();

        final List<Rule> rules = ruleMapper.fromDtoList(List.of(emailRuleDTO, membershipRuleDTO));

        assertNotNull(rules);
        assertEquals(2, rules.size());
        assertRuleIdentity(rules.get(0), emailRuleDTO);
        assertEquals(emailRuleDTO.getEmailDomainIs().getValue(), rules.get(0).getValue());
        assertRuleIdentity(rules.get(1), membershipRuleDTO);
        assertEquals(membershipRuleDTO.getIsMemberOf().getValue(), rules.get(1).getValue());
    }

    @Test
    public void fromDtoWithoutRuleTypeTest() {
        final RuleDTO ruleDTO = TestUtils.buildYoungerThanRuleDTO();
        ruleDTO.setYoungerThan(null);

        assertThrows(IllegalJsonException.class, () -> ruleMapper.fromDto(ruleDTO));
    }

    @Test
    public void fromDtoWithMultipleRuleTypesTest() {
        final RuleDTO ruleDTO = TestUtils.buildYoungerThanRuleDTO();
        ruleDTO.setEmailDomainIs(TestUtils.buildEmailDomainIsRuleDTO().getEmailDomainIs());

        assertThrows(IllegalJsonException.class, () -> ruleMapper.fromDto(ruleDTO));
    }
}
