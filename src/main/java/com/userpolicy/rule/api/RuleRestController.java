package com.userpolicy.rule.api;

import com.userpolicy.common.exception.ErrorResponse;
import com.userpolicy.common.exception.NotFoundException;
import com.userpolicy.rule.dto.RuleDTO;
import com.userpolicy.rule.mapper.GlobalRuleMapper;
import com.userpolicy.rule.model.Rule;
import com.userpolicy.rule.service.RuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/rule")
public class RuleRestController {

    private final RuleService ruleService;
    private final GlobalRuleMapper globalRuleMapper;

    public RuleRestController(final RuleService ruleService, final GlobalRuleMapper globalRuleMapper) {
        this.ruleService = ruleService;
        this.globalRuleMapper = globalRuleMapper;
    }

    @Operation(summary = "Get rule by ID", description = "Returns an rule by its identifier")
    @ApiResponse(responseCode = "200", description = "Rule found")
    @ApiResponse(responseCode = "404", description = "Rule not found",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RuleDTO> getById(@PathVariable final String id) {
        final Rule rule = ruleService.findById(id);
        if (Objects.isNull(rule)) {
            throw new NotFoundException("Rule not found");
        }
        return ResponseEntity.ok(globalRuleMapper.toDto(rule));
    }

    @Operation(summary = "Get all rules", description = "Returns all rules")
    @ApiResponse(responseCode = "200", description = "Rules found")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<RuleDTO>> getAllRules() {
        return ResponseEntity.ok(globalRuleMapper.toDtoList(ruleService.findAll()));
    }

    @Operation(summary = "Create rule", description = "Creates a new rule and returns the created rule.")
    @ApiResponse(responseCode = "201", description = "Rule created")
    @ApiResponse(responseCode = "400", description = "Validation failed or request constraints were violated",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RuleDTO> addRule(@Valid @RequestBody final RuleDTO ruleDTO) {
        final RuleDTO body = globalRuleMapper.toDto(ruleService.createOrUpdate(globalRuleMapper.fromDto(ruleDTO)));
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @Operation(summary = "Create rules", description = "Creates a new rules and returns the created rules.")
    @ApiResponse(responseCode = "201", description = "Rules created")
    @ApiResponse(responseCode = "400", description = "Validation failed or request constraints were violated",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(value = "/addrules", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<RuleDTO>> addRules(@RequestBody @NotEmpty final List<@Valid @NotNull RuleDTO> ruleDTOList) {
        final List<Rule> rules = new ArrayList<>();
        for (RuleDTO ruleDTO : ruleDTOList) {
            rules.add(globalRuleMapper.fromDto(ruleDTO));
        }
        final List<RuleDTO> result = globalRuleMapper.toDtoList(ruleService.addRules(rules));
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @Operation(summary = "Update rule by id", description = "Updates an existing rule.")
    @ApiResponse(responseCode = "200", description = "Rule updated")
    @ApiResponse(responseCode = "400", description = "Validation failed or request constraints were violated",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RuleDTO> updateRule(@Valid @RequestBody final RuleDTO ruleDTO) {
        final RuleDTO body = globalRuleMapper.toDto(ruleService.createOrUpdate(globalRuleMapper.fromDto(ruleDTO)));
        return ResponseEntity.ok(body);
    }

    @Operation(summary = "Delete rule by id", description = "Deletes an exist rule.")
    @ApiResponse(responseCode = "204", description = "Rule deleted")
    @ApiResponse(responseCode = "404", description = "Rule not found",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable("id") final String id) {
        ruleService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}
