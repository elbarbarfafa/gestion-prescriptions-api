package fr.dawan.projetlibre.services;

import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.dawan.projetlibre.exceptions.NotFoundException;
import fr.dawan.projetlibre.mappers.IMapper;

public abstract class BaseCrudService<E, K, D, R extends JpaRepository<E, K>> implements ICrudService<D, K> {

	protected IMapper<E, D> mapper;
	protected R repository;

	protected BaseCrudService(R repository, IMapper<E, D> mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	@Override
	public Collection<D> readAll() {
		return mapper.toDtos(repository.findAll());
	}

	@Override
	public D read(K id) {
		return repository.findById(id).map(mapper::toDto)
				.orElseThrow(() -> new NotFoundException("Entity not found with id: " + id));
	}

	@Override
	public D add(D dto) {
		E entity = mapper.toEntity(dto);
		return mapper.toDto(repository.save(entity));
	}

	@Override
	public void delete(K id) {
		repository.deleteById(id);
	}

	@Override
	public D edit(K id, D dto) {
		E entity = repository.findById(id).orElseThrow(() -> new NotFoundException("Entity not found with id: " + id));
		E updatedEntity = mapper.updateEntity(dto, entity);
		if (updatedEntity != null) {
			return mapper.toDto(repository.save(updatedEntity));
		}
		return null;
	}

}