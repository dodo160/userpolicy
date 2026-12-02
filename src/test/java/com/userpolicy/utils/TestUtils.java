package com.userpolicy.utils;

import com.userpolicy.rule.dto.IntegerValueDTO;
import com.userpolicy.rule.dto.RuleDTO;
import com.userpolicy.rule.dto.StringValueDTO;
import com.userpolicy.rule.model.EmailDomainIsRule;
import com.userpolicy.rule.model.IsMemberOfRule;
import com.userpolicy.rule.model.YoungerThanRule;
import com.userpolicy.user.dto.UserDTO;
import com.userpolicy.user.model.User;

import java.time.LocalDate;
import java.util.Set;

public class TestUtils {

    private TestUtils() {
    }

    public static YoungerThanRule buildYoungerThanRule() {
        final YoungerThanRule rule = new YoungerThanRule();
        rule.setId("younger-than-18");
        rule.setName("Younger than 18");
        rule.setValue("18");
        return rule;
    }

    public static RuleDTO buildYoungerThanRuleDTO() {
        return RuleDTO.builder()
                .id("younger-than-18")
                .name("Younger than 18")
                .youngerThan(IntegerValueDTO.builder().value(18).build())
                .build();
    }

    public static EmailDomainIsRule buildEmailDomainIsRule() {
        final EmailDomainIsRule rule = new EmailDomainIsRule();
        rule.setId("company-email");
        rule.setName("Company email");
        rule.setValue("example.com");
        return rule;
    }

    public static RuleDTO buildEmailDomainIsRuleDTO() {
        return RuleDTO.builder()
                .id("company-email")
                .name("Company email")
                .emailDomainIs(StringValueDTO.builder().value("example.com").build())
                .build();
    }

    public static IsMemberOfRule buildIsMemberOfRule() {
        final IsMemberOfRule rule = new IsMemberOfRule();
        rule.setId("engineering-member");
        rule.setName("Engineering member");
        rule.setValue("engineering");
        return rule;
    }

    public static RuleDTO buildIsMemberOfRuleDTO() {
        return RuleDTO.builder()
                .id("engineering-member")
                .name("Engineering member")
                .isMemberOf(StringValueDTO.builder().value("engineering").build())
                .build();
    }

    public static User buildUser() {
        final User user = new User();
        user.setName("jdoe");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmailAddress("jdoe@mydomain.com");
        user.setBirthDate(LocalDate.of(2000, 1, 1));
        user.setRegisteredOn(LocalDate.of(2026, 1, 1));
        user.getOrganizationUnit().add("engineering");
        user.getOrganizationUnit().add("security");
        user.getPolicy().add("developer-full-access");
        user.getPolicy().add("internal-user");
        return user;
    }

    public static UserDTO buildUserDTO() {
        final UserDTO userDTO = UserDTO.builder()
                .name("jdoe").firstName("John").lastName("Doe")
                .emailAddress("jdoe@mydomain.com").birthDate(LocalDate.of(2000, 1, 1))
                .registeredOn(LocalDate.of(2026, 1, 1)).organizationUnit(Set.of("engineering", "security"))
                .policy(Set.of("developer-full-access", "internal-user")).build();
        return userDTO;
    }
}
