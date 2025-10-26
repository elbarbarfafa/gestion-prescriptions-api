package fr.dawan.projetlibre.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;

import fr.dawan.projetlibre.dtos.PrescriptionDetailDto;
import fr.dawan.projetlibre.entities.Prescription;
import fr.dawan.projetlibre.entities.PrescriptionKey;
import fr.dawan.projetlibre.mappers.IMapper;
import fr.dawan.projetlibre.repositories.PrescriptionRepository;

@Service
public class PrescriptionServiceImpl
		extends BaseCrudService<Prescription, PrescriptionKey, PrescriptionDetailDto, PrescriptionRepository>
		implements IPrescriptionService {

	protected PrescriptionServiceImpl(PrescriptionRepository repository,
			IMapper<Prescription, PrescriptionDetailDto> mapper) {
		super(repository, mapper);
	}

	@Override
	public PagedModel<PrescriptionDetailDto> findPrescriptionsByConsultationNumero(int consultationNumero,
			Pageable pageable) {
		Page<Prescription> prescriptions = repository.findByConsultationNumero(consultationNumero, pageable);
		return new PagedModel<>(prescriptions.map(mapper::toDto));
	}

	public List<PrescriptionDetailDto> replaceAllByConsultationNumero(int consultationNumero,
			List<PrescriptionDetailDto> collectionDto) {
		List<Prescription> presc = new ArrayList<>();
		for (PrescriptionDetailDto prescriptionDto : collectionDto) {
			presc.add(mapper.toEntity(prescriptionDto));
		}
		List<Prescription> currentPrescriptions = repository.findByConsultationNumero(consultationNumero);
		repository.deleteAll(currentPrescriptions);
		List<Prescription> saved = repository.saveAll(presc);
		List<PrescriptionDetailDto> ret = new ArrayList<>();
		for (Prescription prescription : saved) {
			ret.add(mapper.toDto(prescription));
		}
		return ret;
	}

}