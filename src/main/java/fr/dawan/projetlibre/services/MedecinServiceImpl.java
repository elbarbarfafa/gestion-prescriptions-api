package fr.dawan.projetlibre.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;

import fr.dawan.projetlibre.dtos.MedecinDto;
import fr.dawan.projetlibre.entities.Medecin;
import fr.dawan.projetlibre.mappers.IMapper;
import fr.dawan.projetlibre.repositories.MedecinRepository;

@Service
public class MedecinServiceImpl extends BaseCrudService<Medecin, String, MedecinDto, MedecinRepository>
		implements IMedecinService {

	protected MedecinServiceImpl(MedecinRepository repository, IMapper<Medecin, MedecinDto> mapper) {
		super(repository, mapper);
	}

	@Override
	public PagedModel<MedecinDto> getByNumeroMatriculeOuNom(String numeroMatricule, String nom, Pageable pageable) {
		Page<MedecinDto> result = null;
		boolean nomVide = (nom == null || nom.trim().isEmpty());
		boolean matriculeVide = (numeroMatricule == null || numeroMatricule.trim().isEmpty());

		if (nomVide && matriculeVide) {
			// Si les deux paramètres sont vides, retourner tous les médecins
			result = repository.findAll(pageable).map(e -> mapper.toDto(e));
		} else if (nomVide) {
			// Si seul le matricule est fourni, rechercher par matricule uniquement
			result = repository.findByMatriculeContains(numeroMatricule, pageable).map(e -> mapper.toDto(e));
		} else if (matriculeVide) {
			// Si seul le nom est fourni, rechercher par nom uniquement
			result = repository.findByNomContaining(nom, pageable).map(e -> mapper.toDto(e));
		} else {
			// Si les deux paramètres sont fournis, rechercher par nom OU matricule
			result = repository.findByNomContainsOrMatriculeContains(nom, numeroMatricule, pageable).map(e -> mapper.toDto(e));
		}

		return new PagedModel<>(result);
	}

}