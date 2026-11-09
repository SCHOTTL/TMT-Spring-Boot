package com.example.tmt.model;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="participant")
public class Participant {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message= "Le nom du participant est obligatoire")
	@Size(min = 2, max = 255, message = "Le nom doit contenir entre 2 et 255 caractères")
    @Column(name = "name")
	private String name;
	
	@NotBlank(message= "Le mail du participant est obligatoire")
	@Size(min = 2, max = 255, message = "Le mail doit contenir entre 2 et 255 caractères")
    @Column(name = "email",unique=true)
	@Email
	private String email;
	
	@NotBlank(message= "Le poste du participant est obligatoire")
	@Size(min = 2, max = 255, message = "Le poste doit contenir entre 2 et 255 caractères")
    @Column(name = "job")
	private String job;
	
	@ManyToMany
	@JoinTable(name = "participant_convention",joinColumns = @JoinColumn(name = "participant_id"),inverseJoinColumns = @JoinColumn(name = "convention_id")
	)
	private Set<Convention> conventions = new HashSet<>();
}
