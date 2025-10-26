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
public class MedecinDto extends BaseDto {

	@Serial
	private static final long serialVersionUID = -5294276685952684057L;

	@NotNull
	private String matricule;

	@NotNull
	private String nom;

}