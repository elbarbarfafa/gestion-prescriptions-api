package fr.dawan.projetlibre.services;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;

import fr.dawan.projetlibre.dtos.PrescriptionDetailDto;
import fr.dawan.projetlibre.entities.PrescriptionKey;

public interface IPrescriptionService extends ICrudService<PrescriptionDetailDto, PrescriptionKey> {

	/**
	 * Récupérer les prescriptions de médicaments d'une consultation
	 * 
	 * @param consultationNumero numéro de la consultation à mettre à jour
	 * @param pageable pagination des résultats
	 * @return
	 */
	public PagedModel<PrescriptionDetailDto> findPrescriptionsByConsultationNumero(int consultationNumero,
			Pageable pageable);

	/**
	 * Remplacer toutes les prescriptions d'une consultation par une nouvelle liste
	 * de prescriptions
	 * 
	 * @param consultationNumero numéro de la consultation à mettre à jour
	 * @param collectionDto      Liste des prescriptions à remplacer
	 * @return Liste des prescriptions mises à jour
	 */
	public List<PrescriptionDetailDto> replaceAllByConsultationNumero(int consultationNumero,
			List<PrescriptionDetailDto> collectionDto);

}