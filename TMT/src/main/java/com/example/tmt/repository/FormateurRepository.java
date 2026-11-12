package com.example.tmt.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.tmt.model.Formateur;
import com.example.tmt.model.User;

public interface FormateurRepository extends JpaRepository<Formateur, Long> {
	boolean existsByEmail(String email);
	boolean existsByEmailAndIdNot(String email, Long id);
	boolean existsBySirenSiret(String sirenSiret);
	boolean existsBySirenSiretAndIdNot(String sirenSiret, Long id);

}
