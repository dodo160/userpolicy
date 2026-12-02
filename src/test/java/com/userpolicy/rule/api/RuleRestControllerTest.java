package com.userpolicy.rule.api;

import com.userpolicy.common.exception.NotFoundException;
import com.userpolicy.rule.dto.RuleDTO;
import com.userpolicy.rule.mapper.EmailDomainIsRuleMapperImpl;
import com.userpolicy.rule.mapper.GlobalRuleMapperImpl;
import com.userpolicy.rule.mapper.IsMemberOfRuleMapperImpl;
import com.userpolicy.rule.mapper.YoungerThanRuleMapperImpl;
import com.userpolicy.rule.mapper.strategy.RuleMapperStrategy;
import com.userpolicy.rule.model.Rule;
import com.userpolicy.rule.service.RuleService;
import com.userpolicy.utils.TestUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RuleRestController.class)
@Import({RuleMapperStrategy.class, GlobalRuleMapperImpl.class, YoungerThanRuleMapperImpl.class,
        EmailDomainIsRuleMapperImpl.class, IsMemberOfRuleMapperImpl.class})
class RuleRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RuleService ruleService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getByIdTest() throws Exception {
        final Rule rule = TestUtils.buildYoungerThanRule();
        final RuleDTO ruleDTO = TestUtils.buildYoungerThanRuleDTO();

        when(ruleService.findById(rule.getId())).thenReturn(rule);

        mockMvc.perform(get("/rule/{id}", rule.getId())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(ruleDTO)));
    }

    @Test
    void getByIdNotFoundTest() throws Exception {
        when(ruleService.findById("missing")).thenReturn(null);

        mockMvc.perform(get("/rule/{id}", "missing")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void getAllRulesTest() throws Exception {
        final List<Rule> rules = List.of(TestUtils.buildYoungerThanRule());
        final List<RuleDTO> rulesDTO = List.of(TestUtils.buildYoungerThanRuleDTO());
        when(ruleService.findAll()).thenReturn(rules);

        mockMvc.perform(get("/rule")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(rulesDTO)));
    }

    @Test
    void getAllRulesEmptyTest() throws Exception {
        when(ruleService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/rule")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(List.of())));
    }

    @Test
    void addRuleTest() throws Exception {
        final Rule rule = TestUtils.buildYoungerThanRule();
        final RuleDTO ruleDTO = TestUtils.buildYoungerThanRuleDTO();
        final String json = objectMapper.writeValueAsString(ruleDTO);

        when(ruleService.createOrUpdate(rule)).thenReturn(rule);

        mockMvc.perform(post("/rule")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(content().json(json));
    }

    @Test
    void addRuleWithoutTypeTest() throws Exception {
        final RuleDTO ruleDTO = TestUtils.buildYoungerThanRuleDTO();
        ruleDTO.setYoungerThan(null);

        mockMvc.perform(post("/rule")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ruleDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));

        verifyNoInteractions(ruleService);
    }

    @Test
    void addRulesTest() throws Exception {
        final List<Rule> rules = List.of(TestUtils.buildYoungerThanRule());
        final List<RuleDTO> rulesDTO = List.of(TestUtils.buildYoungerThanRuleDTO());
        final String json = objectMapper.writeValueAsString(rulesDTO);

        when(ruleService.addRules(rules)).thenReturn(rules);

        mockMvc.perform(post("/rule/addrules")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(content().json(json));
    }

    @Test
    void updateRuleTest() throws Exception {
        final Rule rule = TestUtils.buildYoungerThanRule();
        final RuleDTO ruleDTO = TestUtils.buildYoungerThanRuleDTO();
        final String json = objectMapper.writeValueAsString(ruleDTO);

        when(ruleService.createOrUpdate(rule)).thenReturn(rule);

        mockMvc.perform(put("/rule")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().json(json));
    }

    @Test
    void deleteRuleTest() throws Exception {
        mockMvc.perform(delete("/rule/{id}", "younger-than-18"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteRuleNotFoundTest() throws Exception {
        doThrow(new NotFoundException("Rule not found")).when(ruleService).deleteById("missing");

        mockMvc.perform(delete("/rule/{id}", "missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }
}
