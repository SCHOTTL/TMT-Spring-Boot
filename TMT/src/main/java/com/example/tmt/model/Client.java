package com.example.tmt.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="client")
public class Client {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message= "Le nom du client est obligatoire")
	@Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    @Column(name = "name", unique=true)
	private String name;
	
	@NotBlank(message= "Le type du client est obligatoire")
	@Size(min = 2, max = 50, message = "Le type doit contenir entre 2 et 50 caractères")
    @Column(name = "type")
	private String type;
	
	@Size(min = 9, max = 14, message = "Le SIREN/SIRET doit contenir entre 9 et 14 caractères")
    @Column(name = "siren_siret",unique=true)
	private String sirenSiret;
	
	@NotBlank(message= "Le représentant du client est obligatoire")
	@Size(min = 2, max = 50, message = "Le représentant doit contenir entre 2 et 50 caractères")
    @Column(name = "representative")
	private String representative;
	
	@NotBlank(message= "Le poste du client est obligatoire")
	@Size(min = 2, max = 50, message = "Le poste doit contenir entre 2 et 50 caractères")
    @Column(name = "job")
	private String job;
	
	@NotBlank(message= "Le mail du client est obligatoire")
	@Size(min = 2, max = 50, message = "Le mail doit contenir entre 2 et 50 caractères")
    @Column(name = "email",unique=true)
	@Email
	private String email;
	
	@NotBlank(message= "Le numéro de téléphone du client est obligatoire")
	@Size(min = 2, max = 50, message = "Le numéro de téléphone doit contenir entre 2 et 50 caractères")
    @Column(name = "phone")
	private String phone;
	
	@NotBlank(message= "L'adresse du client est obligatoire")
	@Size(min = 2, max = 50, message = "L'adresse doit contenir entre 2 et 50 caractères")
    @Column(name = "address")
	private String address;
	
	@NotBlank(message= "Le code postal du client est obligatoire")
	@Size(min = 5, max = 5, message = "Le code postal doit contenir 5 caractères")
    @Column(name = "postal_code")
	@Pattern(regexp = "\\d{5}")
	private String postalCode;
	
	@NotBlank(message= "La ville du client est obligatoire")
	@Size(min = 2, max = 50, message = "La ville doit contenir entre 2 et 50 caractères")
    @Column(name = "city")
	private String city;
	
	@OneToMany(mappedBy = "client", cascade = CascadeType.REMOVE)
	private List<Convention> conventions = new ArrayList<>();
}
