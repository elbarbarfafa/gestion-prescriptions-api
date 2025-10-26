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

import fr.dawan.projetlibre.dtos.MedecinDto;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MedecinControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	private MedecinDto testMedecin;
	
	private MedecinDto testMedecin2;

	@BeforeEach
	void setUp() {
		testMedecin = new MedecinDto();
		testMedecin.setMatricule("MED001");
		testMedecin.setNom("Dr. Martin DUBOIS");
		
		testMedecin2 = new MedecinDto();
		testMedecin2.setMatricule("MED002");
		testMedecin2.setNom("Dr. Sophie LEFEBVRE");
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void testCreateMedecin() throws Exception {
		mockMvc.perform(post("/api/medecins")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testMedecin)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.nom", is("Dr. Martin DUBOIS")))
				.andExpect(jsonPath("$.matricule", is("MED001")));
	}

	@Test
	@WithMockUser(roles = "USER")
	void testGetAllMedecins() throws Exception {
		// Then retrieve all medecins
		mockMvc.perform(get("/api/medecins")
				.param("page", "0")
				.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
				.andExpect(jsonPath("$.content[?(@.nom == 'Dr. Martin DUBOIS')]").exists());
	}

	@Test
	@WithMockUser(roles = "USER")
	void testGetMedecinByMatricule() throws Exception {
		// Then retrieve the medecin by matricule
		mockMvc.perform(get("/api/medecins/{matricule}", "MED001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nom", is("Dr. Martin DUBOIS")))
				.andExpect(jsonPath("$.matricule", is("MED001")));
	}

	@Test
	@WithMockUser(roles = "USER")
	void testUpdateMedecin() throws Exception {
		// Update the medecin
		testMedecin2.setNom("Lefebvre");
		mockMvc.perform(put("/api/medecins/{matricule}", "MED002")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(testMedecin2)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nom", is("Lefebvre")));
	}

	@Test
	@WithMockUser(roles = "USER")
	void testDeleteMedecin() throws Exception {
		// Create a medecin first

		// Delete the medecin
		mockMvc.perform(delete("/api/medecins/{matricule}", "MED003"))
				.andExpect(status().isNoContent());

		// Verify the medecin is deleted
		mockMvc.perform(get("/api/medecins/{matricule}", "MED003"))
				.andExpect(status().isNotFound());
	}

	@Test
	@WithMockUser(roles = "USER")
	void testSearchMedecinsByName() throws Exception {
		// Search by name
		mockMvc.perform(get("/api/medecins")
				.param("nom", "DUBOIS")
				.param("page", "0")
				.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
				.andExpect(jsonPath("$.content[0].nom", is("Dr. Martin DUBOIS")));
	}

	@Test
	@WithMockUser(roles = "USER")
	void testSearchMedecinsByMatricule() throws Exception {
		// Search by matricule
		mockMvc.perform(get("/api/medecins")
				.param("matricule", "MED001")
				.param("page", "0")
				.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
				.andExpect(jsonPath("$.content[0].matricule", is("MED001")));
	}

	@Test
	@WithMockUser(roles = "USER")
	void testSearchMedecinsByNameAndMatricule() throws Exception {
		// Search by both name and matricule
		mockMvc.perform(get("/api/medecins")
				.param("nom", "Dubois")
				.param("matricule", "MED001")
				.param("page", "0")
				.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
				.andExpect(jsonPath("$.content[0].nom", is("Dr. Martin DUBOIS")))
				.andExpect(jsonPath("$.content[0].matricule", is("MED001")));
	}

	@Test
	@WithMockUser(roles = "USER")
	void testSearchWithEmptyResults() throws Exception {
		mockMvc.perform(get("/api/medecins")
				.param("nom", "NonExistant")
				.param("page", "0")
				.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(0)));
	}

	@Test
	void testUnauthorizedAccess() throws Exception {
		mockMvc.perform(get("/api/medecins"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@WithMockUser(roles = "USER")
	void testPagination() throws Exception {
		// Create multiple medecins
		for (int i = 1; i <= 5; i++) {
			MedecinDto medecin = new MedecinDto();
			medecin.setMatricule("MED00" + i);
			medecin.setNom("Medecin" + i);
			
			mockMvc.perform(post("/api/medecins")
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(medecin)));
		}

		// Test pagination
		mockMvc.perform(get("/api/medecins")
				.param("page", "0")
				.param("size", "3"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(3)))
				.andExpect(jsonPath("$.page.totalElements", greaterThanOrEqualTo(5)))
				.andExpect(jsonPath("$.page.totalPages", greaterThanOrEqualTo(2)));
	}
}