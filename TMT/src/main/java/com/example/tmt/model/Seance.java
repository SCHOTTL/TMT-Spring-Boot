package com.example.tmt.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "seance")
public class Seance {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull(message = "La date de la séance est obligatoire")
	@Column(name = "date", nullable = false)
	private LocalDate date;

	@NotNull(message = "La convention de la séance est obligatoire")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "convention_id", nullable = false)
	private Convention convention;
}