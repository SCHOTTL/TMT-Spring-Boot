package com.example.tmt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.example.tmt.model.Client;

public interface ClientRepository extends JpaRepository <Client,Long> {
	Optional<Client> findByEmail(String email);
	boolean existsByEmail(String email);
}
