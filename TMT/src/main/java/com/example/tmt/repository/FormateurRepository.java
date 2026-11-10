package com.example.tmt.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.tmt.model.Formateur;
import com.example.tmt.model.User;

public interface FormateurRepository extends JpaRepository<Formateur, Long> {
	Optional<User> findByEmail(String email);
	boolean existsByEmail(String email);
}
