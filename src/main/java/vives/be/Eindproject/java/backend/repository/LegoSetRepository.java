package vives.be.Eindproject.java.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vives.be.Eindproject.java.backend.model.LegoSet;

public interface LegoSetRepository extends JpaRepository<LegoSet, Long> {

	Optional<LegoSet> findBySetNumber(String setNumber);
}
