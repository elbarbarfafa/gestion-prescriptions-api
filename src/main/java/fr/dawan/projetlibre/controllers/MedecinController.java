package fr.dawan.projetlibre.controllers;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.dawan.projetlibre.dtos.MedecinDto;
import fr.dawan.projetlibre.services.IMedecinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(path = "/api/medecins")
@Tag(name = "Médecins", description = "Opérations liées aux médecins")
public class MedecinController {

	private final IMedecinService service;
	
	public MedecinController(IMedecinService medecinService) {
		this.service=medecinService;
	}

	/**
	 * Récupérer tous les médecins
	 * 
	 * @param nom       Rechercher un ou des médecins ayant le nom spécifié
	 *                  <i>[OPTIONEL]</i>
	 * @param matricule Rechercher un ou des médecins ayant le numéro de matricule
	 *                  renseigné <i>[OPTIONEL]</i>
	 * @param pageable  S'il est nécessaire de naviguer entre les pages
	 * @return Une collection paginable des médecins
	 */
	@GetMapping
	@Operation(summary = "Récupère les médecins", description = "Récupère la liste des patient sous forme paginée")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Liste des patients récupérée avec succès") })
	public PagedModel<MedecinDto> all(@RequestParam(required = false) String nom,
			@RequestParam(required = false) String matricule, @ParameterObject Pageable pageable) {
		return service.getByNumeroMatriculeOuNom(matricule, nom, pageable);
	}

}