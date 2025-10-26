package fr.dawan.projetlibre.mappers;

import java.util.Collection;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import fr.dawan.projetlibre.dtos.MedecinDto;
import fr.dawan.projetlibre.entities.Medecin;

@Mapper(componentModel = "spring")
public interface MedecinMapper extends IMapper<Medecin, MedecinDto> {

	@Override
	Collection<Medecin> toEntities(Collection<MedecinDto> dtos);

	@Override
	@Mapping(target = "consultations", ignore = true)
	Medecin toEntity(MedecinDto dto);

	@Override
	@Mapping(target = "consultations", ignore = true)
	Medecin updateEntity(MedecinDto dto, @MappingTarget Medecin entity);

}