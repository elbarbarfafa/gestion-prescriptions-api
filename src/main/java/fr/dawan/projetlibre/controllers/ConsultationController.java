package fr.dawan.projetlibre.controllers;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import fr.dawan.projetlibre.dtos.ConsultationDto;
import fr.dawan.projetlibre.dtos.PrescriptionDetailDto;
import fr.dawan.projetlibre.services.IConsultationService;
import fr.dawan.projetlibre.services.IPrescriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping(path = "/api/consultations")
@Tag(name = "Consultations", description = "Opérations liées aux consultations")
public class ConsultationController {

	private final IConsultationService service;
	private final IPrescriptionService prescriptionService;

	public ConsultationController(IConsultationService service, IPrescriptionService prescriptionService) {
		this.service= service;
		this.prescriptionService = prescriptionService;
	}
	
	@PostMapping
	@Operation(summary = "Créer une nouvelle entité", description = "Crée une nouvelle entité avec les données fournies")
	@ApiResponses(value = { @ApiResponse(responseCode = "201", description = "Entité créée avec succès"),
			@ApiResponse(responseCode = "400", description = "Données d'entrée invalides") })
	public ResponseEntity<ConsultationDto> add(@RequestBody @Valid ConsultationDto dto) {
		return new ResponseEntity<>(service.add(dto), HttpStatus.CREATED);
	}

	@PutMapping(path = "/{id}")
	@Operation(summary = "Mettre à jour une entité", description = "Met à jour une entité existante avec les données fournies")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Entité mise à jour avec succès"),
			@ApiResponse(responseCode = "404", description = "Entité non trouvée"),
			@ApiResponse(responseCode = "400", description = "Données d'entrée invalides") })
	public ResponseEntity<ConsultationDto> edit(@Parameter(description = "Identifiant de l'entité") @PathVariable int id,
			@RequestBody @Valid ConsultationDto dto) {
		ConsultationDto updatedDto = service.edit(id, dto);
		return new ResponseEntity<>(updatedDto, HttpStatus.OK);
	}


	@GetMapping(path = "/{id}")
	@Operation(summary = "Récupérer une entité", description = "Récupère une entité par son identifiant")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Entité trouvée"),
			@ApiResponse(responseCode = "404", description = "Entité non trouvée") })
	public ResponseEntity<ConsultationDto> get(@Parameter(description = "Identifiant de l'entité") @PathVariable int id) {
		ConsultationDto dto = service.read(id);
		return new ResponseEntity<>(dto, HttpStatus.OK);
	}

	@DeleteMapping(path = "/{id}")
	@Operation(summary = "Supprimer une entité", description = "Supprime une entité par son identifiant")
	@ApiResponses(value = { @ApiResponse(responseCode = "204", description = "Entité supprimée avec succès") })
	public ResponseEntity<Void> delete(@Parameter(description = "Identifiant de l'entité") @PathVariable int id) {
		service.delete(id);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}

	/**
	 * Détailler les médicaments prescrits dans une consultation
	 * 
	 * @param id       Identifiant de la consultation
	 * @param pageable Pagination des résultats
	 * @return La liste paginée des prescriptions associées à la consultation
	 */
	@GetMapping(path = "/{id}/medicaments")
	@Operation(summary = "Récupère les médicaments", description = "Récupère la liste des médicaments prescrits pour une consultation donnée")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Liste des médicaments récupérée avec succès"),
			@ApiResponse(responseCode = "404", description = "Consultation non trouvée") })
	public PagedModel<PrescriptionDetailDto> getMedicaments(@PathVariable int id, @ParameterObject Pageable pageable) {
		return prescriptionService.findPrescriptionsByConsultationNumero(id, pageable);
	}

	/**
	 * Cette route permet de remplacer l'ensemble des prescriptions
	 * 
	 * @param id               : de la consultation
	 * @param prescriptionsDto : Liste des prescriptions à attribuer à cette
	 *                         consultation
	 * @return La liste des prescriptions attribuées
	 */
	@PutMapping(path = "/{id}/prescriptions")
	@Operation(summary = "Met à jour les prescriptions", description = "Remplace les prescriptions pour une consultation donnée")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Prescriptions mises à jour avec succès"),
			@ApiResponse(responseCode = "404", description = "Consultation non trouvée") })
	public List<PrescriptionDetailDto> updatePrescriptions(@PathVariable int id,
			@RequestBody List<PrescriptionDetailDto> prescriptionsDto) {
		return prescriptionService.replaceAllByConsultationNumero(id, prescriptionsDto);
	}

	/**
	 * Joint un document à une consultation
	 * 
	 * @param id   : de la consultation
	 * @param file : le fichier à joindre
	 * @return La consultation mise à jour avec le document joint
	 */
	@PostMapping("/{id}/document")
	@Operation(summary = "Joint un document à une consultation", description = "Permet de joindre un document à une consultation")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Prescriptions mises à jour avec succès"),
			@ApiResponse(responseCode = "404", description = "Consultation non trouvée") })
	public ConsultationDto uploadDocument(@PathVariable int id, @RequestParam(required = true) MultipartFile file) {
		return service.setDocument(id, file);
	}

}
