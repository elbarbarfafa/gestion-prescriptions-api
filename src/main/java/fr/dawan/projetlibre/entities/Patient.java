package fr.dawan.projetlibre.entities;

import java.util.Collections;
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
public class Patient {

	@Id
	@Column(length = 15)
	private String numeroSecuriteSociale;

	@Column(length = 150)
	private String nom;

	@OneToMany(mappedBy = "patient")
	private Set<Consultation> consultations;

	public Set<Consultation> getConsultations() {
		return Collections.unmodifiableSet(consultations);
	}

	public void addConsultation(Consultation consultation) {
		this.consultations.add(consultation);
		consultation.setPatient(this);
	}

}
