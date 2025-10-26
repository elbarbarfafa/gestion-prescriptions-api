package fr.dawan.projetlibre.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;

import fr.dawan.projetlibre.dtos.PatientDto;
import fr.dawan.projetlibre.entities.Patient;
import fr.dawan.projetlibre.mappers.IMapper;
import fr.dawan.projetlibre.repositories.PatientRepository;

@Service
public class PatientService extends BaseCrudService<Patient, String, PatientDto, PatientRepository>
		implements IPatientService {

	public PatientService(PatientRepository repository, IMapper<Patient, PatientDto> mapper) {
		super(repository, mapper);
	}

	@Override
	public PagedModel<PatientDto> getAll(String nom, String numeroSecu, Pageable pageable) {
		Page<PatientDto> result = null;

		boolean nomVide = (nom == null || nom.trim().isEmpty());
		boolean numSecuVide = (numeroSecu == null || numeroSecu.trim().isEmpty());

		if (nomVide && numSecuVide) {
			// Si les deux paramètres sont vides, retourner tous les médecins
			result = repository.findAll(pageable).map(e -> mapper.toDto(e));
		} else if (nomVide) {
			// Si seul le matricule est fourni, rechercher par matricule uniquement
			result = repository.findByNumeroSecuriteSocialeContains(numeroSecu, pageable).map(e -> mapper.toDto(e));
		} else if (numSecuVide) {
			// Si seul le nom est fourni, rechercher par nom uniquement
			result = repository.findByNomContains(nom, pageable).map(e -> mapper.toDto(e));
		} else {
			// Si les deux paramètres sont fournis, rechercher par nom OU matricule
			result = repository.findByNomOrNumeroSecuriteSociale(nom, numeroSecu, pageable).map(e -> mapper.toDto(e));
		}

		return new PagedModel<>(result);
	}

}
