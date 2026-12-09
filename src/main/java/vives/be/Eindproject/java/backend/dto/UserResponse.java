package vives.be.Eindproject.java.backend.dto;

import vives.be.Eindproject.java.backend.model.Role;

public record UserResponse(Long id, String username, String email, Role role) {
}
