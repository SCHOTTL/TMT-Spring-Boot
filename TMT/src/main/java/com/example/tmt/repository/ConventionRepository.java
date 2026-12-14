package com.example.tmt.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.tmt.model.Convention;

public interface ConventionRepository extends JpaRepository<Convention,Long> {
	/** Conventions d'un client (ex. GET /api/clients/{id}/conventions). */
	List<Convention> findByClientId(Long clientId);

	/** Conventions d'une formation (ex. GET /api/formations/{id}/conventions). */
	List<Convention> findByFormationId(Long formationId);
	
	@Override
	@EntityGraph(attributePaths = {"client", "formation"})
	Page<Convention> findAll(Pageable pageable);
}
