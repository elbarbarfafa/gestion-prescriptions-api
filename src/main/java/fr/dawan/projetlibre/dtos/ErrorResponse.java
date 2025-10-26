package fr.dawan.projetlibre.dtos;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(SnakeCaseStrategy.class)
public class ErrorResponse {
	private int status;
	private String error;
	private String message;
	private String path;
	private LocalDateTime timestamp;
	private Map<String, String> validationErrors;

	public ErrorResponse(int status, String error, String message, String path, LocalDateTime timestamp) {
		this.status = status;
		this.error = error;
		this.message = message;
		this.path = path;
		this.timestamp = timestamp;
	}

	public ErrorResponse(int status, String error, String message, String path, LocalDateTime timestamp,
			Map<String, String> validationErrors) {
		this(status, error, message, path, timestamp);
		this.validationErrors = validationErrors;
	}

	// Getters et Setters
	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(LocalDateTime timestamp) {
		this.timestamp = timestamp;
	}

	public Map<String, String> getValidationErrors() {
		return validationErrors;
	}

	public void setValidationErrors(Map<String, String> validationErrors) {
		this.validationErrors = validationErrors;
	}
}