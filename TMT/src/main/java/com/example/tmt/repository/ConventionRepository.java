package com.example.tmt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.tmt.model.Convention;

public interface ConventionRepository extends JpaRepository<Convention,Long> {

}
