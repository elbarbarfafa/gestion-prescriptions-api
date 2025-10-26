package fr.dawan.projetlibre.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class PrescriptionKey {

	@Column(name = "medicament_code")
	String medicamentCode;

	@Column(name = "consultation_numero")
	int consultationNumero;

	public String getMedicamentCode() {
		return medicamentCode;
	}

	public void setMedicamentCode(String medicamentCode) {
		this.medicamentCode = medicamentCode;
	}

	public int getConsultationNumero() {
		return consultationNumero;
	}

	public void setConsultationNumero(int consultationNumero) {
		this.consultationNumero = consultationNumero;
	}

}