package com.example.tmt.dto;

/**
 * A10 - Exceptional Conditions : réponse d'erreur uniforme pour toute l'API.
 *
 * @param status    code HTTP
 * @param message   message lisible par l'appelant (jamais de stack trace)
 * @param requestId identifiant de corrélation issu du MDC (lien avec les logs serveur)
 */
public record ErrorResponse(int status, String message, String requestId) {}
