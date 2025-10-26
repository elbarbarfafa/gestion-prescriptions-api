package fr.dawan.projetlibre.exceptions;

import java.io.Serial;

public class StorageException extends RuntimeException {

	@Serial
	private static final long serialVersionUID = -635364035922382242L;

	public StorageException(String message) {
		super(message);
	}

	public StorageException(String message, Throwable cause) {
		super(message, cause);
	}

}
