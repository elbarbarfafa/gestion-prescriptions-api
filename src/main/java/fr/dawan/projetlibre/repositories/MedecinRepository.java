package fr.dawan.projetlibre.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.dawan.projetlibre.entities.Medecin;

@Repository
public interface MedecinRepository extends JpaRepository<Medecin, String> {

	/**
	 * Méthode pour rechercher un médecin par son nom ou son numéro de matricule.
	 *
	 * @param nom       Le nom du médecin à rechercher.
	 * @param matricule Le numéro de matricule du médecin à rechercher.
	 * @param pageable  Un objet Pageable pour la pagination des résultats.
	 * @return Une page de médecins correspondant aux critères de recherche.
	 */
	Page<Medecin> findByNomContainsOrMatriculeContains(String nom, String matricule, Pageable pageable);

	/**
	 * Méthode pour rechercher un médecin par son nom uniquement.
	 *
	 * @param nom      Le nom du médecin à rechercher.
	 * @param pageable Un objet Pageable pour la pagination des résultats.
	 * @return Une page de médecins correspondant au nom recherché.
	 */
	Page<Medecin> findByNomContaining(String nom, Pageable pageable);

	/**
	 * Méthode pour rechercher un médecin par son numéro de matricule uniquement.
	 *
	 * @param matricule Le numéro de matricule du médecin à rechercher.
	 * @param pageable  Un objet Pageable pour la pagination des résultats.
	 * @return Une page de médecins correspondant au matricule recherché.
	 */
	Page<Medecin> findByMatriculeContains(String matricule, Pageable pageable);

}