package com.example.tmt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.tmt.model.Formateur;

public interface FormateurRepository extends JpaRepository<Formateur, Long> {
	boolean existsByEmail(String email);
	boolean existsByEmailAndIdNot(String email, Long id);
	boolean existsBySirenSiret(String sirenSiret);
	boolean existsBySirenSiretAndIdNot(String sirenSiret, Long id);

}
