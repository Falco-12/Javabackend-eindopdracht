package be.vives.ti.dto;

import be.vives.ti.model.Role;

public record UserResponse(Long id, String username, String email, Role role) {
}
