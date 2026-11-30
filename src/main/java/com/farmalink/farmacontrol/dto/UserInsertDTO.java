package com.farmalink.farmacontrol.dto;

import com.farmalink.farmacontrol.entities.enums.Profile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserInsertDTO(
        @NotNull String name,
        @NotNull String login,
        @NotBlank Profile profile,
        @NotNull String password
        )
{}
