package com.example.tmt.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="convention")
public class Convention {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "client_id", nullable = false)
	@NotNull
	private Client client;
	
	@NotBlank(message= "Le rythme de la formation est obligatoire")
	@Size(min = 2, max = 255, message = "Le rythme doit contenir entre 2 et 255 caractères")
    @Column(name = "rythm")
	private String rythm;
	
	@NotNull(message="le nombre de participants est obligatoire")
	@Column(name="nb_participants")
	@Positive(message="la valeur doit être obligatoirement positive")
	private Integer nbParticipants;
	
	@NotNull(message="le nombre de séances est obligatoire")
	@Column(name="nb_seances")
	@Positive(message="la valeur doit être obligatoirement positive")
	private Integer nbSeances;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "formation_id", nullable = false)
	@NotNull
	private Formation formation;

	@OneToMany(mappedBy = "convention", cascade = CascadeType.REMOVE)
	private List<Seance> seances = new ArrayList<>();

	@ManyToMany(mappedBy = "conventions")
	private Set<Participant> participants = new HashSet<>();
	
	 @CreationTimestamp
	 private Instant createdAt;
	 
	 @UpdateTimestamp
	 private Instant updatedAt;
}
