package fr.dawan.projetlibre.entities;

import java.time.LocalDateTime;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table
public class Consultation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int numero;

	@Column(nullable = false)
	private LocalDateTime date;

	@ManyToOne(targetEntity = Medecin.class)
	private Medecin medecin;

	@ManyToOne(targetEntity = Patient.class)
	private Patient patient;

	@OneToMany(mappedBy = "consultation", cascade = CascadeType.ALL, orphanRemoval = true)
	private Set<Prescription> prescriptions;

	@Column(name = "document_path")
	private String documentPath = null;

	@Column(name = "document_name")
	private String documentName = null;

	@Column(name = "document_type")
	private String documentType = null;

	public void addPrescription(Prescription prescription) {
		this.prescriptions.add(prescription);
		prescription.setConsultation(this);
	}
}