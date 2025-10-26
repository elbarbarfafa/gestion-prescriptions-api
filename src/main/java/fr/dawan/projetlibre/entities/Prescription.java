package fr.dawan.projetlibre.entities;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table
@Getter
@Setter
public class Prescription {

	@EmbeddedId
	PrescriptionKey id;

	@ManyToOne
	@MapsId("medicamentCode")
	@JoinColumn(name = "medicament_code")
	private Medicament medicament;

	@ManyToOne
	@MapsId("consultationNumero")
	@JoinColumn(name = "consultation_numero")
	private Consultation consultation;

	@Column
	private int nombrePrises;

	public Prescription() {
		this.id = new PrescriptionKey();
	}

	public void setMedicament(Medicament medicament) {
		if (id == null) {
			id = new PrescriptionKey();
		}
		this.id.setMedicamentCode(medicament.getCode());
		this.medicament = medicament;
	}

	public void setConsultation(Consultation consultation) {
		if (id == null) {
			id = new PrescriptionKey();
		}
		this.id.setConsultationNumero(consultation.getNumero());
		this.consultation = consultation;
	}
}