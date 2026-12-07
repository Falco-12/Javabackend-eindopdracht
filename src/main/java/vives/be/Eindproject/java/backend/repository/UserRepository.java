package vives.be.Eindproject.java.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vives.be.Eindproject.java.backend.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

	boolean existsByUsername(String username);

	boolean existsByEmail(String email);

	Optional<User> findByUsername(String username);
}
