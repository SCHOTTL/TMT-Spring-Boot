package com.example.tmt.exception;

import java.util.stream.Collectors;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.ErrorResponse;
import com.example.tmt.security.CorrelationIdFilter;

import lombok.extern.slf4j.Slf4j;

/**
 * A10 - Mishandling of Exceptional Conditions : gestionnaire global d'exceptions.
 * <p>
 * Garantit :
 * <ul>
 *   <li>Un format de réponse d'erreur uniforme ({@link ErrorResponse})</li>
 *   <li>L'absence de stack traces dans les réponses HTTP</li>
 *   <li>La distinction entre erreurs métier (4xx, loguées en WARN) et erreurs
 *       système inattendues (5xx, loguées en ERROR)</li>
 *   <li>L'inclusion du {@code requestId} MDC dans chaque réponse d'erreur
 *       pour faciliter la corrélation avec les logs</li>
 * </ul>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * Erreurs applicatives explicites lancées par les services
	 * via {@link ResponseStatusException}.
	 */
	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException ex) {
		if (ex.getStatusCode().is5xxServerError()) {
			log.error("A10 - Erreur serveur : {}", ex.getReason(), ex);
		} else {
			log.warn("A10 - Erreur applicative {} : {}", ex.getStatusCode().value(), ex.getReason());
		}
		return ResponseEntity
			.status(ex.getStatusCode())
			.body(new ErrorResponse(ex.getStatusCode().value(), ex.getReason(), requestId()));
	}

	/**
	 * Violations de contraintes Bean Validation ({@code @Valid} sur les DTOs).
	 * Renvoie tous les messages de validation concaténés.
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
		String message = ex.getBindingResult().getFieldErrors().stream()
			.map(FieldError::getDefaultMessage)
			.collect(Collectors.joining(", "));
		log.warn("A10 - Validation échouée : {}", message);
		return ResponseEntity
			.badRequest()
			.body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), message, requestId()));
	}

	/**
	 * Corps de requête JSON illisible (syntaxe invalide, type incompatible).
	 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
		log.warn("A10 - Corps de requête illisible : {}", ex.getMessage());
		return ResponseEntity
			.badRequest()
			.body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Corps de la requête invalide", requestId()));
	}

	/**
	 * Catch-all : toute exception non prévue.
	 * Logue l'erreur complète en ERROR mais ne renvoie qu'un message générique
	 * pour ne pas exposer d'informations internes.
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
		log.error("A10 - Exception non gérée [requestId={}] : {}", requestId(), ex.getMessage(), ex);
		return ResponseEntity
			.internalServerError()
			.body(new ErrorResponse(
				HttpStatus.INTERNAL_SERVER_ERROR.value(),
				"Une erreur interne est survenue",
				requestId()));
	}

	private String requestId() {
		return MDC.get(CorrelationIdFilter.MDC_KEY);
	}
}
