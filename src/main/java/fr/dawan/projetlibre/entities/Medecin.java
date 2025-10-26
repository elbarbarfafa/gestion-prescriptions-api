package fr.dawan.projetlibre.entities;

import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table
@Getter
@Setter
public class Medecin {

	@Id
	private String matricule;

	@Column(length = 150)
	private String nom;

	@OneToMany(mappedBy = "medecin")
	private Set<Consultation> consultations;

	public void addConsultation(Consultation consultation) {
		this.consultations.add(consultation);
		consultation.setMedecin(this);
	}
}