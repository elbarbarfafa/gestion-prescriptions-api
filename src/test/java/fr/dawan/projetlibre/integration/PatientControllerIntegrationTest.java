package fr.dawan.projetlibre.integration;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import fr.dawan.projetlibre.dtos.PatientDto;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PatientControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	private PatientDto testPatient;

	@BeforeEach
	void setUp() {
		testPatient = new PatientDto();
		testPatient.setNumeroSecuriteSociale("1234567890123");
		testPatient.setNom("Dupont");
	}

	@Test
	@WithMockUser(roles = "USER")
	void testCreatePatient() throws Exception {
		mockMvc.perform(post("/api/patients")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testPatient)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.nom", is("Dupont")))
				.andExpect(jsonPath("$.numero_securite_sociale", is("1234567890123")));
	}

	@Test
	@WithMockUser(roles = "USER")
	void testGetAllPatients() throws Exception {
		// Create a patient first
		mockMvc.perform(post("/api/patients")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testPatient)));

		// Then retrieve all patients
		mockMvc.perform(get("/api/patients")
				.param("page", "0")
				.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
				.andExpect(jsonPath("$.content[?(@.nom == 'Dupont')]").exists());
	}

	@Test
	@WithMockUser(roles = "USER")
	void testGetPatientById() throws Exception {
		// Create a patient first
		String response = mockMvc.perform(post("/api/patients")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testPatient)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		PatientDto createdPatient = objectMapper.readValue(response, PatientDto.class);

		// Then retrieve the patient by ID
		mockMvc.perform(get("/api/patients/{id}", createdPatient.getNumeroSecuriteSociale()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nom", is("Dupont")));
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void testUpdatePatient() throws Exception {
		// Create a patient first
		String response = mockMvc.perform(post("/api/patients")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testPatient)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		PatientDto createdPatient = objectMapper.readValue(response, PatientDto.class);

		// Update the patient
		createdPatient.setNom("Martin");
		mockMvc.perform(put("/api/patients/{id}", createdPatient.getNumeroSecuriteSociale())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(createdPatient)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nom", is("Martin")));
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void testDeletePatient() throws Exception {
		// Create a patient first
		String response = mockMvc.perform(post("/api/patients")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testPatient)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		PatientDto createdPatient = objectMapper.readValue(response, PatientDto.class);

		// Delete the patient
		mockMvc.perform(delete("/api/patients/{id}", createdPatient.getNumeroSecuriteSociale()))
				.andExpect(status().isNoContent());

		// Verify the patient is deleted
		mockMvc.perform(get("/api/patients/{id}", createdPatient.getNumeroSecuriteSociale()))
				.andExpect(status().isNotFound());
	}

	@Test
	@WithMockUser(roles = "USER")
	void testSearchPatientsByName() throws Exception {
		// Create a patient first
		mockMvc.perform(post("/api/patients")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testPatient)));

		// Search by name
		mockMvc.perform(get("/api/patients")
				.param("nom", "Dupont")
				.param("page", "0")
				.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
				.andExpect(jsonPath("$.content[0].nom", is("Dupont")));
	}

	@Test
	@WithMockUser(roles = "USER")
	void testSearchPatientsBySecuNumber() throws Exception {
		// Search by security number
		mockMvc.perform(get("/api/patients")
				.param("secu", "234567890123456")
				.param("page", "0")
				.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
				.andExpect(jsonPath("$.content[0].numero_securite_sociale", is("234567890123456")));
	}

	@Test
	@WithMockUser(roles = "USER")
	void testGetPatientConsultations() throws Exception {
		// Create a patient first
		mockMvc.perform(post("/api/patients")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testPatient)));

		// Get patient consultations
		mockMvc.perform(get("/api/patients/{secu}/consultations", "1234567890123")
				.param("page", "0")
				.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());
	}

	@Test
	void testUnauthorizedAccess() throws Exception {
		mockMvc.perform(get("/api/patients"))
				.andExpect(status().isUnauthorized());
	}
}