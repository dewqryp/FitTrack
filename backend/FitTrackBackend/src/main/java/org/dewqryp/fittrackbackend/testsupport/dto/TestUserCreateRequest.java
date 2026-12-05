package org.dewqryp.fittrackbackend.testsupport.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.dewqryp.fittrackbackend.user.entity.Role;

public record TestUserCreateRequest(@NotBlank String firstName, @NotBlank String lastName, @Email @NotBlank String email, @Size(min = 8, max = 50) @NotBlank String password, @NotNull Role role){
}
