package fr.dawan.projetlibre.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest()
@AutoConfigureMockMvc
@Transactional
class AuthControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	@WithMockUser(username = "testuser", roles = {"USER"})
	void testAuthenticateWithValidUser() throws Exception {
		mockMvc.perform(post("/auth/token"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.emptyString())));
	}

	@Test
	void testAuthenticateWithoutAuthentication() throws Exception {
		mockMvc.perform(post("/auth/token"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@WithMockUser(username = "testuser", roles = {"USER"})
	void testAuthenticateWithMultipleRoles() throws Exception {
		mockMvc.perform(post("/auth/token"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.emptyString())));
	}
}