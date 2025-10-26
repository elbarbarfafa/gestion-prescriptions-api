package fr.dawan.projetlibre.services;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import fr.dawan.projetlibre.dtos.ConsultationDto;
import fr.dawan.projetlibre.entities.Consultation;
import fr.dawan.projetlibre.exceptions.NotFoundException;
import fr.dawan.projetlibre.mappers.IMapper;
import fr.dawan.projetlibre.repositories.ConsultationRepository;
import fr.dawan.projetlibre.storage.IStorageService;

@Service
public class ConsultationServiceImpl
		extends BaseCrudService<Consultation, Integer, ConsultationDto, ConsultationRepository>
		implements IConsultationService {

	private final IStorageService storageService;

	public ConsultationServiceImpl(ConsultationRepository consultationRepository,
			IMapper<Consultation, ConsultationDto> consultationMapper, IStorageService storageService) {
		super(consultationRepository, consultationMapper);
		this.storageService = storageService;
	}

	public PagedModel<ConsultationDto> findByPatientNumeroSecurite(String numSecu, Pageable pageable) {
		return new PagedModel<>(repository.findByPatientNumeroSecuriteSociale(numSecu, pageable).map(mapper::toDto));
	}

	@Override
	public ConsultationDto setDocument(Integer numero, MultipartFile file) throws NotFoundException {
		String path = storageService.store(file); // On récupère le chemin du fichier une fois stocké
		Consultation consultation = repository.findById(numero)
				.orElseThrow(() -> new NotFoundException("Consultation not found with id: " + numero));
		consultation.setDocumentPath(path);
		consultation.setDocumentName(file.getOriginalFilename());
		consultation.setDocumentType(file.getContentType());
		consultation = repository.save(consultation); // On sauvegarde la consultation une fois le document associé
		return mapper.toDto(consultation);
	}

}
