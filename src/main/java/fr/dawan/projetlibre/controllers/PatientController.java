package fr.dawan.projetlibre.controllers;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.dawan.projetlibre.dtos.ConsultationDto;
import fr.dawan.projetlibre.dtos.PatientDto;
import fr.dawan.projetlibre.services.IConsultationService;
import fr.dawan.projetlibre.services.IPatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(path = "/api/patients")
@Tag(name = "Patients", description = "Opérations liées aux patients")
public class PatientController {

	private final IPatientService service;
	protected IConsultationService consultationService;

	public PatientController(IPatientService patientService, IConsultationService consultationService) {
		this.service=patientService;
		this.consultationService = consultationService;
	}

	/**
	 * Récupérer les consultations d'un patient
	 * 
	 * @param secu     Le numéro de sécurité sociale du patient
	 * @param pageable S'il est nécessaire de naviguer entre les pages
	 * @return Une collection paginable des consultations du patient
	 */
	@GetMapping(path = "/{secu}/consultations")
	@Operation(summary = "Récupère les consultations", description = "Récupère la liste des consultations pour un patient donné")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Liste des consultations récupérée avec succès"),
			@ApiResponse(responseCode = "404", description = "Patient non trouvé") })
	public PagedModel<ConsultationDto> getConsultations(
			@Parameter(description = "Identifiant du patient") @PathVariable String secu,
			@ParameterObject Pageable pageable) {
		return consultationService.findByPatientNumeroSecurite(secu, pageable);
	}

	/**
	 * Récupérer tous les patients
	 * 
	 * @param nom      Rechercher un ou des patients ayant le nom spécifié
	 *                 <i>[OPTIONEL]</i>
	 * @param secu     Rechercher un ou des patients ayant le numéro de sécurité
	 *                 sociale renseigné <i>[OPTIONEL]</i>
	 * @param pageable S'il est nécessaire de naviguer entre les pages
	 * @return Une collection paginable des patients
	 */
	@GetMapping()
	@Operation(summary = "Récupère les patients", description = "Récupère la liste des patient sous forme paginée")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Liste des patients récupérée avec succès") })
	public PagedModel<PatientDto> all(
			@Parameter(description = "Nom du patient à rechercher") @RequestParam(required = false) String nom,
			@Parameter(description = "Numéro de sécurité sociale du patient à rechercher") @RequestParam(required = false) String secu,
			@ParameterObject Pageable pageable) {
		return service.getAll(nom, secu, pageable);
	}

}