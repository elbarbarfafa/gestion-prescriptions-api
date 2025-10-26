package fr.dawan.projetlibre.services;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.multipart.MultipartFile;

import fr.dawan.projetlibre.dtos.ConsultationDto;
import fr.dawan.projetlibre.exceptions.NotFoundException;

public interface IConsultationService extends ICrudService<ConsultationDto, Integer> {

	/**
	 * Ensemble des consultations d’un patient paginés
	 * 
	 * @param numSecu  Le numéro de sécurité sociale du patient
	 * @param pageable Les paramètres de pagination
	 * @return une page de consultations
	 */
	public PagedModel<ConsultationDto> findByPatientNumeroSecurite(String numSecu, Pageable pageable);

	/**
	 * Ajoute un document à une consultation
	 * 
	 * @param numero Le numéro de la consultation
	 * @param file   Le fichier à ajouter
	 * @return
	 */
	public ConsultationDto setDocument(Integer numero, MultipartFile file) throws NotFoundException;

}