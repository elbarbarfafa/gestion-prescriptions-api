package fr.dawan.projetlibre.services;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;

import fr.dawan.projetlibre.dtos.PatientDto;

public interface IPatientService extends ICrudService<PatientDto, String> {

	/**
	 * Retourne une collection de patients en fonction des critères de recherche
	 * 
	 * @param nom du patient recherché (<i>optionnel</i>)
	 * @param numeroSecu numéro de sécurité sociale recherché (<i>optionnel</i>)
	 * @param pageable permet de naviguer dans une collection paginable
	 * @return Une liste de patients paginée
	 */
	PagedModel<PatientDto> getAll(String nom, String numeroSecu, Pageable pageable);

}
