package com.userpolicy.rule.repository;

import com.userpolicy.rule.model.Rule;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RuleRepository extends CrudRepository<Rule, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Rule r where r.id = :id")
    Optional<Rule> findByIdForUpdate(@Param("id") String id);
}
