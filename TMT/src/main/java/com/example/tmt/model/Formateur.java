package com.example.tmt.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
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
@Table(name="formateur")
public class Formateur {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message= "Le prénom du formateur est obligatoire")
	@Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
    @Column(name = "firstname")
	private String firstname;
	
	@NotBlank(message= "Le nom du formateur est obligatoire")
	@Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    @Column(name = "lastname")
	private String lastname;
	
	@NotBlank(message= "Le mail du formateur est obligatoire")
	@Size(min = 2, max = 50, message = "Le mail doit contenir entre 2 et 50 caractères")
    @Column(name = "email",unique=true)
	@Email
	private String email;
	
	@NotBlank(message= "Le numéro de téléphone du formateur est obligatoire")
	@Size(min = 2, max = 50, message = "Le numéro de téléphone doit contenir entre 2 et 50 caractères")
    @Column(name = "phone")
	private String phone;
	
	@NotBlank(message = "Le type du formateur est obligatoire")
	@Size(min = 2, max = 50, message = "Le type doit contenir entre 2 et 50 caractères")
	@Column(name = "type")
	private String type;

	@NotBlank(message = "Le SIREN/SIRET du formateur est obligatoire")
	@Size(min = 9, max = 14, message = "Le SIREN/SIRET doit contenir entre 9 et 14 caractères")
	@Column(name = "siren_siret", unique = true)
	private String sirenSiret;
	
	@OneToMany(mappedBy = "trainer", cascade = CascadeType.REMOVE)
	private List<Formation> formations = new ArrayList<>();
}
