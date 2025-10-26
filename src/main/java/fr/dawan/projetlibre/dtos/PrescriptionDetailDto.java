package fr.dawan.projetlibre.dtos;

import java.io.Serial;

import com.fasterxml.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@JsonNaming(SnakeCaseStrategy.class)
@Getter
@Setter
public class PrescriptionDetailDto extends BaseDto {

	@Serial
	private static final long serialVersionUID = 2354686542714557478L;

	@NotNull
	@Min(value = 1, message = "Le numéro de consultation doit être supérieur ou égal à 1")
	private Integer numeroConsultation;

	@NotBlank(message = "Le code du médicament ne peut pas être vide")
	private String medicamentCode;

	private String medicamentLibelle;

	@NotNull
	@Min(value = 1, message = "Le nombre de prises doit être supérieur ou égal à 1")
	private Integer nombrePrises;

}