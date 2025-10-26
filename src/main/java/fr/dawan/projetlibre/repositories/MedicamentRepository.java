package fr.dawan.projetlibre.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.dawan.projetlibre.entities.Medicament;

@Repository
public interface MedicamentRepository extends JpaRepository<Medicament, String> {

}
