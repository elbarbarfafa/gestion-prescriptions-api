package fr.dawan.projetlibre.dtos;

import java.io.Serial;
import java.time.LocalDateTime;

import com.fasterxml.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@JsonNaming(SnakeCaseStrategy.class)
@Getter
@Setter
public class ConsultationDto extends BaseDto {

	@Serial
	private static final long serialVersionUID = -5402276836342598757L;

	private int numero;

	@Future(message = "La date de la consultation doit être dans le futur ou le présent")
	private LocalDateTime date;

	@NotBlank(message = "Le matricule du médecin ne peut pas être vide")
	private String medecinMatricule;

	@NotBlank(message = "Le numéro de sécurité sociale du patient ne peut pas être vide")
	private String patientNumeroSecuriteSociale;

	private String documentPath;

	private String documentName;

	private String documentType;
}
