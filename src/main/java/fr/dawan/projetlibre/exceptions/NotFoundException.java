package fr.dawan.projetlibre.exceptions;

import java.io.Serial;

/**
 * Exception thrown when a requested resource is not found. This exception can
 * be used in various contexts, such as when a user tries to access a resource
 * that does not exist in the system.
 */
public class NotFoundException extends RuntimeException {

	@Serial
	private static final long serialVersionUID = 2442881706301638581L;

	public NotFoundException() {
		super("Resource not found");
	}

	/**
	 * Constructs a new NotFoundException with the specified detail message.
	 *
	 * @param message the detail message
	 */
	public NotFoundException(String message) {
		super(message);
	}

}
