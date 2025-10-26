package fr.dawan.projetlibre.mappers;

import java.util.Collection;

import org.mapstruct.MappingTarget;

public interface IMapper<E, D> {

	D toDto(E entity);

	E toEntity(D dto);

	Collection<D> toDtos(Collection<E> entities);

	Collection<E> toEntities(Collection<D> dtos);

	E updateEntity(D dto, @MappingTarget E entity);

}
