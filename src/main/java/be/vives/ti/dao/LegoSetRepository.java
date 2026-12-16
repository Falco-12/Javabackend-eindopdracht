package be.vives.ti.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import be.vives.ti.model.LegoSet;

public interface LegoSetRepository extends JpaRepository<LegoSet, Long> {

	Optional<LegoSet> findBySetNumber(String setNumber);
}
