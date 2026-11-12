package com.example.tmt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.tmt.model.Formation;

public interface FormationRepository extends JpaRepository<Formation,Long> {
	public boolean existsByName(String name);
	boolean existsByNameAndIdNot(String name, Long id);
}
