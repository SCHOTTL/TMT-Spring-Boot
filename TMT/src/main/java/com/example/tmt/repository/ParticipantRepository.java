package com.example.tmt.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.tmt.model.Participant;
import com.example.tmt.model.User;

public interface ParticipantRepository extends JpaRepository<Participant,Long>{
	Optional<User> findByEmail(String email);
	boolean existsByEmail(String email);
}
