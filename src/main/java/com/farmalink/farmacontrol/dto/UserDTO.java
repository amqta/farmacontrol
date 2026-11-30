package com.farmalink.farmacontrol.dto;

import com.farmalink.farmacontrol.entities.User;
import com.farmalink.farmacontrol.entities.enums.Profile;

import java.util.UUID;

public record UserDTO(
        UUID id,
        String name,
        String login,
        Profile profile,
        boolean active) {

    public UserDTO(User entity) {
        this(
                entity.getId(),
                entity.getName(),
                entity.getLogin(),
                entity.getProfile(),
                entity.isActive());
    }
}
