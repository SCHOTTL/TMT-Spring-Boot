package com.example.tmt.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="formation")
public class Formation {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message= "Le nom de la formation est obligatoire")
	@Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    @Column(name = "name", unique=true)
	private String name;
	
	@NotBlank(message= "L'objectif général de la formation est obligatoire")
	@Size(min = 2, max=255 ,message = "L'objectif général doit contenir minimum 2 caractères")
    @Column(name = "global_objective")
	private String globalObjective;
	
	@NotBlank(message= "L'objectif pédagogique de la formation est obligatoire")
	@Size(min = 2, message = "L'objectif pédagogique doit contenir minimum 2 caractères")
    @Column(name = "educational_objective",columnDefinition = "TEXT")
	private String educationalObjective;
	
	@NotBlank(message= "Le programme de la formation est obligatoire")
	@Size(min = 2, message = "Le programme doit contenir minimum 2 caractères")
    @Column(name = "program",columnDefinition = "TEXT")
	private String program;
	
	@NotNull(message= "La durée de la formation est obligatoire")
    @Column(name = "duration")
	@Positive(message="la valeur doit être obligatoirement positive")
	private Integer duration;
	
	@NotBlank(message= "Les prérequis de la formation est obligatoire")
	@Size(min = 2, max=255,message = "Les prérequis doivent contenir minimum 2 caractères")
    @Column(name = "prerequisites")
	private String prerequisites;
	
	@NotNull(message= "Le nombre de participants à la formation est obligatoire")
    @Column(name = "participants")
	@Positive(message="la valeur doit être obligatoirement positive")
	private Integer participants;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "formateur_id")
	private Formateur trainer;
	
	@NotNull(message= "Le statut la formation est obligatoire")
    @Column(name = "status")
	private Boolean status;
	
	@NotBlank(message= "Le public visé par la formation est obligatoire")
	@Size(min = 2, max = 255, message = "Le public visé doit contenir entre 2 et 255 caractères")
    @Column(name = "public_vise")
	private String publicVise;
	
	@NotBlank(message= "Le rythme de la formation est obligatoire")
	@Size(min = 2, max = 255, message = "Le rythme doit contenir entre 2 et 255 caractères")
    @Column(name = "rythm")
	private String rythm;
	
	@NotBlank(message= "Le lieu de la formation est obligatoire")
	@Size(min = 2, max = 255, message = "Le lieu doit contenir entre 2 et 255 caractères")
    @Column(name = "place")
	private String place;
	
	@NotNull(message= "Le prix de la formation est obligatoire")
    @Column(name = "price")
	@Positive(message="la valeur doit être obligatoirement supérieur ou égale à 0")
	private Integer price;
	
	@NotBlank(message= "Les horaires de la formation sont obligatoires")
	@Size(min = 2, max = 255, message = "Les horaires doivent contenir entre 2 et 255 caractères")
    @Column(name = "horaires")
	private String horaires;
	
	@NotNull(message= "Le nombre minimum de participants à la formation est obligatoire")
    @Column(name = "min_participants")
	@Positive(message="la valeur doit être obligatoirement positive")
	private Integer minParticipants;
	
	@NotBlank(message= "Le contact de la formation est obligatoire")
	@Size(min = 2, max = 255, message = "Le contact doit contenir entre 2 et 255 caractères")
    @Column(name = "contact")
	private String contact;
	
	 @OneToMany(mappedBy = "formation", cascade = CascadeType.REMOVE)
	 private List<Convention> conventions = new ArrayList<>();
	  
	 @CreationTimestamp
	 private Instant createdAt;
	 
	 @UpdateTimestamp
	 private Instant updatedAt;
}

