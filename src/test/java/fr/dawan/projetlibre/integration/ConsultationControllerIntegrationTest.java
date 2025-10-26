package fr.dawan.projetlibre.integration;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import fr.dawan.projetlibre.dtos.ConsultationDto;
import fr.dawan.projetlibre.dtos.PrescriptionDetailDto;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ConsultationControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	private ConsultationDto testConsultation;

	@BeforeEach
	void setUp() {

		// Create test consultation
		testConsultation = new ConsultationDto();
		testConsultation.setDate(LocalDateTime.now().plusDays(1));
		testConsultation.setMedecinMatricule("MED001");
		testConsultation.setPatientNumeroSecuriteSociale("123456789012345");
	}

	@Test
	@WithMockUser(roles = "USER")
	void testCreateConsultation() throws Exception {
		// Create consultation
		mockMvc.perform(post("/api/consultations")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testConsultation)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.medecin_matricule", is("MED001")))
				.andExpect(jsonPath("$.patient_numero_securite_sociale", is("123456789012345")));
	}

	@Test
	@WithMockUser(roles = "USER")
	void testGetConsultationById() throws Exception {

		ConsultationDto testConsultation2 = new ConsultationDto();
		testConsultation2.setDate(LocalDateTime.now().plusDays(1));
		testConsultation2.setMedecinMatricule("MED001");
		testConsultation2.setPatientNumeroSecuriteSociale("123456789012345");
		
		
		String response = mockMvc.perform(post("/api/consultations")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testConsultation2)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		ConsultationDto created = objectMapper.readValue(response, ConsultationDto.class);

		// Get consultation by ID
		mockMvc.perform(get("/api/consultations/{id}", created.getNumero()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.medecin_matricule", is("MED001")))
				.andExpect(jsonPath("$.patient_numero_securite_sociale", is("123456789012345")));
	}

	@Test
	@WithMockUser(roles = "USER")
	void testUpdateConsultation() throws Exception {
		
		String response = mockMvc.perform(post("/api/consultations")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testConsultation)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		ConsultationDto created = objectMapper.readValue(response, ConsultationDto.class);

		// Update consultation - modify date
		created.setDate(LocalDateTime.now().plusDays(2));
		mockMvc.perform(put("/api/consultations/{id}", created.getNumero())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(created)))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = "USER")
	void testDeleteConsultation() throws Exception {
		
		String response = mockMvc.perform(post("/api/consultations")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testConsultation)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		ConsultationDto created = objectMapper.readValue(response, ConsultationDto.class);

		// Delete consultation
		mockMvc.perform(delete("/api/consultations/{id}", created.getNumero()))
				.andExpect(status().isNoContent());

		// Verify deletion
		mockMvc.perform(get("/api/consultations/{id}", created.getNumero()))
				.andExpect(status().isNotFound());
	}

	@Test
	@WithMockUser(roles = "USER")
	void testGetMedicamentsForConsultation() throws Exception {
		String response = mockMvc.perform(post("/api/consultations")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testConsultation)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		ConsultationDto created = objectMapper.readValue(response, ConsultationDto.class);

		// Get medicaments for consultation
		mockMvc.perform(get("/api/consultations/{id}/medicaments", created.getNumero())
				.param("page", "0")
				.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());
	}

	@Test
	@WithMockUser(roles = "USER")
	void testUpdatePrescriptions() throws Exception {
		
		String response = mockMvc.perform(post("/api/consultations")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testConsultation)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		ConsultationDto created = objectMapper.readValue(response, ConsultationDto.class);

		// Create prescription data with correct properties
		PrescriptionDetailDto prescription1 = new PrescriptionDetailDto();
		prescription1.setNumeroConsultation(created.getNumero());
		prescription1.setMedicamentCode("PARA500");
		prescription1.setNombrePrises(3);

		PrescriptionDetailDto prescription2 = new PrescriptionDetailDto();
		prescription2.setNumeroConsultation(created.getNumero());
		prescription2.setMedicamentCode("IBUP400");
		prescription2.setNombrePrises(2);

		List<PrescriptionDetailDto> prescriptions = Arrays.asList(prescription1, prescription2);

		// Update prescriptions
		mockMvc.perform(put("/api/consultations/{id}/prescriptions", created.getNumero())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(prescriptions)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].medicament_code", is("PARA500")))
				.andExpect(jsonPath("$[1].medicament_code", is("IBUP400")));
	}

	@Test
	@WithMockUser(roles = "USER")
	void testUploadDocument() throws Exception {
		
		String response = mockMvc.perform(post("/api/consultations")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testConsultation)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		ConsultationDto created = objectMapper.readValue(response, ConsultationDto.class);

		// Create mock file
		MockMultipartFile file = new MockMultipartFile(
				"file",
				"document.pdf",
				"application/pdf",
				"Test document content".getBytes());

		// Upload document
		mockMvc.perform(multipart("/api/consultations/{id}/document", created.getNumero())
				.file(file))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.document_name", is("document.pdf")))
				.andExpect(jsonPath("$.document_type", is("application/pdf")))
				.andExpect(jsonPath("$.document_path").exists());
	}

	@Test
	@WithMockUser(roles = "USER")
	void testGetNonExistentConsultation() throws Exception {
		mockMvc.perform(get("/api/consultations/{id}", 99999))
				.andExpect(status().isNotFound());
	}

	@Test
	void testUnauthorizedAccess() throws Exception {
		mockMvc.perform(get("/api/consultations/1"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@WithMockUser(roles = "USER")
	void testInvalidConsultationData() throws Exception {
		// Try to create consultation without required fields
		ConsultationDto invalidConsultation = new ConsultationDto();
		
		mockMvc.perform(post("/api/consultations")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(invalidConsultation)))
				.andExpect(status().isBadRequest());
	}
}