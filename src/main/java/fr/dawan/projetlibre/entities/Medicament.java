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
@Setter
@Getter
public class Medicament {

	@Id
	private String code;

	@Column(length = 300)
	private String libelle;

	@OneToMany(mappedBy = "medicament")
	private Set<Prescription> prescriptions;

	public Set<Prescription> getPrescriptions() {
		return Collections.unmodifiableSet(prescriptions);
	}

	public void addPrescription(Prescription prescription) {
		this.prescriptions.add(prescription);
		prescription.setMedicament(this);
	}

}