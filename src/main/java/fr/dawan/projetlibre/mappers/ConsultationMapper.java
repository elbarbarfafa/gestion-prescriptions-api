package fr.dawan.projetlibre.mappers;

import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import fr.dawan.projetlibre.dtos.ConsultationDto;
import fr.dawan.projetlibre.entities.Consultation;

@Mapper(componentModel = "spring")
public interface ConsultationMapper extends IMapper<Consultation, ConsultationDto> {

	@Override
	@Mapping(target = "numero", ignore = true)
	@Mapping(target = "medecin.matricule", source = "medecinMatricule")
	@Mapping(target = "patient.numeroSecuriteSociale", source = "patientNumeroSecuriteSociale")
	@Mapping(target = "documentPath", ignore = true)
	@Mapping(target = "documentName", ignore = true)
	@Mapping(target = "documentType", ignore = true)
	@Mapping(target = "prescriptions", ignore = true)
	Consultation toEntity(ConsultationDto dto);

	@Override
	@Mapping(target = "numero", ignore = true)
	@Mapping(target = "medecin.matricule", source = "medecinMatricule")
	@Mapping(target = "patient.numeroSecuriteSociale", source = "patientNumeroSecuriteSociale")
	@Mapping(target = "documentPath", ignore = true)
	@Mapping(target = "documentName", ignore = true)
	@Mapping(target = "documentType", ignore = true)
	@Mapping(target = "prescriptions", ignore = true)
	Consultation updateEntity(ConsultationDto dto, @MappingTarget Consultation entity);

	@Override
	@InheritInverseConfiguration(name = "toEntity")
	@Mapping(target = "numero", source = "numero")
	@Mapping(target = "documentPath", source = "documentPath")
	@Mapping(target = "documentName", source = "documentName")
	@Mapping(target = "documentType", source = "documentType")
	ConsultationDto toDto(Consultation entity);

}
