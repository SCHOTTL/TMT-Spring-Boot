package com.example.tmt.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.tmt.model.Participant;
import com.example.tmt.model.User;

public interface ParticipantRepository extends JpaRepository<Participant,Long>{
	boolean existsByEmail(String email);

	boolean existsByEmailAndIdNot(String email, Long id);

	/** Participants inscrits à une convention (parcourt la collection "conventions"). */
	List<Participant> findByConventionsId(Long conventionId);
}
