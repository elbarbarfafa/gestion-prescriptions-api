package fr.dawan.projetlibre.mappers;

import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import fr.dawan.projetlibre.dtos.PrescriptionDetailDto;
import fr.dawan.projetlibre.entities.Prescription;

@Mapper(componentModel = "spring")
public interface PrescriptionMapper extends IMapper<Prescription, PrescriptionDetailDto> {

	@Override
	@Mapping(target = "medicamentCode", source = "medicament.code")
	@Mapping(target = "medicamentLibelle", source = "medicament.libelle")
	@Mapping(target = "numeroConsultation", source = "consultation.numero")
	PrescriptionDetailDto toDto(Prescription entity);

	@Override
	@InheritInverseConfiguration(name = "toDto")
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "medicament.libelle", ignore = true)
	Prescription toEntity(PrescriptionDetailDto dto);

	@Override
	@InheritInverseConfiguration(name = "toDto")
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "medicament", ignore = true)
	@Mapping(target = "consultation", ignore = true)
	Prescription updateEntity(PrescriptionDetailDto dto, @MappingTarget Prescription entity);

}