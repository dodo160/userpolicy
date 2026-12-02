package com.userpolicy.user.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserDTO {

    @NotBlank(message = "Missing user name")
    private String name;
    @NotBlank(message = "Missing user firstName")
    private String firstName;
    @NotBlank(message = "Missing user lastName")
    private String lastName;
    @Email(message = "Incorrect email format")
    @NotBlank(message = "Missing user emailAddress")
    private String emailAddress;
    @NotNull(message = "Missing user birthDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate birthDate;
    @NotNull(message = "Missing user registeredOn")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate registeredOn;
    @Size(min = 1, message = "At least one organization unit is required")
    private Set<String> organizationUnit;
    private Set<String> policy;
}
