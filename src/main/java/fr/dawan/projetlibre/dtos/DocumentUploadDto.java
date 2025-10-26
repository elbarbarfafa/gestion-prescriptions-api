package fr.dawan.projetlibre.dtos;

import java.io.Serial;
import java.io.Serializable;

import com.fasterxml.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import lombok.Getter;

@JsonNaming(SnakeCaseStrategy.class)
@Getter
public class DocumentUploadDto implements Serializable {

	@Serial
	private static final long serialVersionUID = -3232825621439990857L;

	 private final String filename;
	 private final String contentType;
	 private final byte[] content;
	 
	 public DocumentUploadDto(String filename, String contentType, byte[] content) {
		super();
		this.filename = filename;
		this.contentType = contentType;
		this.content = content;
	 }
	
	 
	 
}
