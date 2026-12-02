package com.userpolicy.rule.mapper;

import com.userpolicy.rule.dto.RuleDTO;
import com.userpolicy.rule.enums.RuleType;
import com.userpolicy.rule.model.Rule;
import com.userpolicy.rule.model.YoungerThanRule;

import java.util.List;

public interface RuleMapper<E extends Rule, D extends RuleDTO> {

    D toDto(E entity);

    E fromDto(D dto);

    List<D> toDtoList(List<E> list);

    List<E> fromDtoList(List<D> list);

    default RuleType getRuleType() {
        return null;
    }

    default Integer convertToIntegerValue(final Rule entity) {
        try {
            if (entity instanceof YoungerThanRule) {
                return Integer.valueOf(entity.getValue());
            } else {
                return null;
            }
        } catch (final NumberFormatException e) {
            throw new com.userpolicy.common.exception.NumberFormatException("Invalid integer value: " + entity.getValue());
        }
    }
}
