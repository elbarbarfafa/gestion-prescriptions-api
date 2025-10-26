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
public class MedicamentDto extends BaseDto {

	@Serial
	private static final long serialVersionUID = -7996468323011073051L;

	@NotNull
	private String code;

	@NotNull
	private String libelle;

}