package fr.dawan.projetlibre.controllers;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import fr.dawan.projetlibre.dtos.ErrorResponse;
import fr.dawan.projetlibre.exceptions.NotFoundException;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.persistence.EntityNotFoundException;

/**
 * Gestionnaire global d'exceptions pour l'API REST.
 * 
 * Cette classe intercepte toutes les exceptions levées par les contrôleurs et
 * les transforme en réponses HTTP appropriées avec des messages d'erreur
 * standardisés.
 * 
 * Les réponses d'erreur sont formatées de manière cohérente et incluent : - Le
 * code de statut HTTP - Un message d'erreur descriptif - Le timestamp de
 * l'erreur - Le chemin de la requête qui a causé l'erreur - Les détails de
 * validation pour les erreurs de validation
 * 
 * @author EL BARBARY
 * @version 1.0
 * @since 1.0
 */
@RestControllerAdvice
@Hidden // Cache cette classe de la documentation Swagger car ce sont des erreurs
public class GlobalExceptionHandler {

	private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
	
	/**
	 * Gère les exceptions de type NotFoundException (ressources non trouvées).
	 * 
	 * Cette méthode est appelée lorsqu'une ressource demandée n'existe pas dans la
	 * base de données. Elle retourne une réponse HTTP 404 avec un message d'erreur
	 * personnalisé.
	 * 
	 * @param ex      L'exception NotFoundException levée
	 * @param request La requête web qui a causé l'exception
	 * @return ResponseEntity contenant les détails de l'erreur avec le statut HTTP
	 *         404
	 */
	@ExceptionHandler(NotFoundException.class)
	@ApiResponse(responseCode = "404", description = "Ressource non trouvée", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException ex, WebRequest request) {
		if(logger.isWarnEnabled()) logger.warn("Ressource non trouvée - URI: {} - Message: {}", request.getDescription(false), ex.getMessage());
		ErrorResponse error = new ErrorResponse(HttpStatus.NOT_FOUND.value(), "Ressource non trouvée", ex.getMessage(),
				request.getDescription(false), LocalDateTime.now());
		return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
	}

	/**
	 * Gère les exceptions de type EntityNotFoundException de JPA.
	 * 
	 * Cette méthode intercepte les exceptions EntityNotFoundException levées par
	 * JPA lorsqu'une entité n'est pas trouvée lors d'opérations de base de données.
	 * 
	 * @param ex      L'exception EntityNotFoundException levée
	 * @param request La requête web qui a causé l'exception
	 * @return ResponseEntity contenant les détails de l'erreur avec le statut HTTP
	 *         404
	 */
	@ExceptionHandler(EntityNotFoundException.class)
	@ApiResponse(responseCode = "404", description = "Entité non trouvée", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	public ResponseEntity<ErrorResponse> handleEntityNotFound(EntityNotFoundException ex, WebRequest request) {
		if(logger.isWarnEnabled()) logger.warn("Entité JPA non trouvée - URI: {} - Message: {}", request.getDescription(false), ex.getMessage());	
		ErrorResponse error = new ErrorResponse(HttpStatus.NOT_FOUND.value(), "Entité non trouvée", ex.getMessage(),
				request.getDescription(false), LocalDateTime.now());
		return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
	}

	/**
	 * Gère les erreurs de validation des arguments de méthode.
	 * 
	 * Cette méthode est appelée lorsque les données envoyées dans une requête ne
	 * passent pas les validations définies par les annotations de validation
	 * (comme @Valid, @NotNull, @Size, etc.).
	 * 
	 * Elle collecte toutes les erreurs de validation et les retourne dans un format
	 * structuré permettant au client de savoir exactement quels champs sont en
	 * erreur.
	 * 
	 * @param ex      L'exception MethodArgumentNotValidException contenant les
	 *                erreurs de validation
	 * @param request La requête web qui a causé l'exception
	 * @return ResponseEntity contenant les détails des erreurs de validation avec
	 *         le statut HTTP 400
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ApiResponse(responseCode = "400", description = "Erreur de validation des données", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex,
			WebRequest request) {
		Map<String, String> errors = new HashMap<>();
		ex.getBindingResult().getAllErrors().forEach(error -> {
			String fieldName = ((FieldError) error).getField();
			String errorMessage = error.getDefaultMessage();
			errors.put(fieldName, errorMessage);
		});
		if(logger.isInfoEnabled()) logger.info("Erreur de validation - URI: {} - Champs en erreur: {}", request.getDescription(false), errors.keySet());
		if(logger.isDebugEnabled())	logger.debug("Détails des erreurs de validation - URI: {} - Erreurs: {}", request.getDescription(false), errors);

		ErrorResponse error = new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Erreur de validation",
				"Les données fournies ne sont pas valides", request.getDescription(false), LocalDateTime.now(), errors);
		return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}

	/**
	 * Gère les exceptions de type IllegalArgumentException.
	 * 
	 * Cette méthode intercepte les exceptions levées lorsqu'un argument passé à une
	 * méthode est invalide ou inapproprié.
	 * 
	 * @param ex      L'exception IllegalArgumentException levée
	 * @param request La requête web qui a causé l'exception
	 * @return ResponseEntity contenant les détails de l'erreur avec le statut HTTP
	 *         400
	 */
	@ExceptionHandler(IllegalArgumentException.class)
	@ApiResponse(responseCode = "400", description = "Argument invalide", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
		if(logger.isWarnEnabled()) logger.warn("Argument invalide - URI: {} - Message: {}", 
				request.getDescription(false), ex.getMessage());
		
		ErrorResponse error = new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Argument invalide", ex.getMessage(),
				request.getDescription(false), LocalDateTime.now());
		return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}

	/**
	 * Gestionnaire d'exceptions générique pour toutes les autres exceptions non
	 * gérées.
	 * 
	 * Cette méthode agit comme un filet de sécurité pour capturer toutes les
	 * exceptions qui ne sont pas explicitement gérées par les autres méthodes du
	 * gestionnaire. Elle retourne une erreur générique sans exposer les détails
	 * internes de l'application pour des raisons de sécurité.
	 * 
	 * @param ex      L'exception générique levée
	 * @param request La requête web qui a causé l'exception
	 * @return ResponseEntity contenant un message d'erreur générique avec le statut
	 *         HTTP 500
	 */
	@ExceptionHandler(Exception.class)
	@ApiResponse(responseCode = "500", description = "Erreur interne du serveur", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, WebRequest request) {
		if(logger.isErrorEnabled()) logger.error("Erreur inattendue - URI: {} - Type: {} - Message: {}", 
				request.getDescription(false), ex.getClass().getSimpleName(), ex.getMessage(), ex);
		
		ErrorResponse error = new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Erreur interne du serveur",
				"Une erreur inattendue s'est produite", request.getDescription(false), LocalDateTime.now());
		return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
	}

}