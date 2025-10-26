package fr.dawan.projetlibre.services;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;

import fr.dawan.projetlibre.dtos.MedecinDto;

public interface IMedecinService extends ICrudService<MedecinDto, String> {

	/**
	 * Méthode pour récupérer un médecin par son numéro de matricule ou par son nom.
	 *
	 * @param numeroMatricule Le numéro de matricule du médecin à rechercher.
	 * @param nom             Le nom du médecin à rechercher.
	 * @param pageable        Un objet Pageable pour la pagination des résultats.
	 * @return Un objet MedecinDto correspondant au médecin trouvé, ou null si aucun
	 *         médecin n'est trouvé.
	 */
	PagedModel<MedecinDto> getByNumeroMatriculeOuNom(String numeroMatricule, String nom, Pageable pageable);

}