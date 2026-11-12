package com.example.tmt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.example.tmt.model.Client;

public interface ClientRepository extends JpaRepository <Client,Long> {
	boolean existsByName(String name);
	boolean existsByEmail(String email);
	boolean existsByNameAndIdNot(String name, Long id);
	boolean existsByEmailAndIdNot(String email, Long id);
}
