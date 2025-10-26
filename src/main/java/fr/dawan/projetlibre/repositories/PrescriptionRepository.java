package fr.dawan.projetlibre.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.dawan.projetlibre.entities.Prescription;
import fr.dawan.projetlibre.entities.PrescriptionKey;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, PrescriptionKey> {

	Page<Prescription> findByConsultationNumero(Integer id, Pageable pageable);

	List<Prescription> findByConsultationNumero(Integer id);

	// List<Prescription> findBy

}