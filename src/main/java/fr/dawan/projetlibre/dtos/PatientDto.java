package fr.dawan.projetlibre.dtos;

import java.io.Serial;

import com.fasterxml.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@JsonNaming(SnakeCaseStrategy.class)
@Getter
@Setter
public class PatientDto extends BaseDto {

	@Serial
	private static final long serialVersionUID = 3048486742953088634L;

	@NotNull
	private String numeroSecuriteSociale;

	@NotNull
	private String nom;

}