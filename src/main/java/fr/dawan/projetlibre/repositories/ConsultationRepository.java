package fr.dawan.projetlibre.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.dawan.projetlibre.entities.Consultation;

@Repository
public interface ConsultationRepository extends JpaRepository<Consultation, Integer> {

	/**
	 * Récupère une page de consultations pour un patient donné par son numéro de sécurité sociale.
	 * @param numSecu le numéro de sécurité sociale du patient
	 * @param pageable les informations de pagination
	 * @return une page de consultations associées au patient
	 */
	Page<Consultation> findByPatientNumeroSecuriteSociale(String numSecu, Pageable pageable);

}