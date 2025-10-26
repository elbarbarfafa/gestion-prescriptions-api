package fr.dawan.projetlibre.mappers;

import java.util.Collection;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import fr.dawan.projetlibre.dtos.PatientDto;
import fr.dawan.projetlibre.entities.Patient;

@Mapper(componentModel = "spring")
public interface PatientMapper extends IMapper<Patient, PatientDto> {

	@Override
	PatientDto toDto(Patient entity);

	@Override
	Collection<PatientDto> toDtos(Collection<Patient> entities);

	@Override
	Collection<Patient> toEntities(Collection<PatientDto> dtos);

	@Override
	@Mapping(target = "consultations", ignore = true)
	Patient toEntity(PatientDto dto);

	@Override
	@Mapping(target = "consultations", ignore = true)
	Patient updateEntity(PatientDto dto, @MappingTarget Patient entity);

}
