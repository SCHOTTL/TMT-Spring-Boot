package com.example.tmt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.tmt.model.Seance;

public interface SeanceRepository extends JpaRepository<Seance,Long> {
	List<Seance> findByConventionIdOrderByDateAsc(Long conventionId);

	/** Nombre de séances déjà planifiées pour une convention (à comparer avec nbSeances). */
	long countByConventionId(Long conventionId);
}
