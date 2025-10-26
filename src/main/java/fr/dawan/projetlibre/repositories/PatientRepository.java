package fr.dawan.projetlibre.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.dawan.projetlibre.entities.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, String> {

	Page<Patient> findAll(Pageable pageable);
	
	/**
	 * Récupère une page de patients dont le nom contient la chaîne de caractères
	 * @param nom Nom du patient à rechercher
	 * @param pageable Pagination des résultats
	 * @return Une page de patients dont le nom contient la chaîne de caractères spécifiée
	 */
	Page<Patient> findByNomContains(String nom, Pageable pageable);

	/**
	 * Récupère une page de patients dont le nom contient la chaîne de caractères
	 * @param numeroSecuriteSociale Numéro de sécurité sociale du patient à rechercher
	 * @param pageable Pagination des résultats
	 * @return Une page de patients dont le numéro de sécurité sociale contient la chaîne de caractères spécifiée
	 */
	Page<Patient> findByNumeroSecuriteSocialeContains(String numeroSecuriteSociale, Pageable pageable);

	/**
	 * Récupère une page de patients dont le nom ou le numéro de sécurité sociale
	 * @param nom Nom du patient à rechercher
	 * @param numeroSecuriteSociale Numéro de sécurité sociale du patient à rechercher
	 * @param pageable Pagination des résultats
	 * @return Une page de patients dont le nom ou le numéro de sécurité sociale contient la chaîne de caractères spécifiée
	 */
	Page<Patient> findByNomOrNumeroSecuriteSociale(String nom, String numeroSecuriteSociale, Pageable pageable);

}