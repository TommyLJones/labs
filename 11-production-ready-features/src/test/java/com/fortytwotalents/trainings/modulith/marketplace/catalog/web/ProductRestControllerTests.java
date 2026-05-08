package com.fortytwotalents.trainings.modulith.marketplace.catalog.web;

import com.fortytwotalents.trainings.modulith.marketplace.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ApplicationModuleTest(webEnvironment = RANDOM_PORT, classes = TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@Sql("/test-products-data.sql")
class ProductRestControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void shouldGetProducts() throws Exception {
		mockMvc.perform(get("/api/products"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data").isArray())
			.andExpect(jsonPath("$.totalElements", is(15)))
			.andExpect(jsonPath("$.pageNumber", is(1)))
			.andExpect(jsonPath("$.totalPages", is(2)))
			.andExpect(jsonPath("$.isFirst", is(true)))
			.andExpect(jsonPath("$.isLast", is(false)))
			.andExpect(jsonPath("$.hasNext", is(true)))
			.andExpect(jsonPath("$.hasPrevious", is(false)));
	}

	@Test
	void shouldGetProductByCode() throws Exception {
		mockMvc.perform(get("/api/products/{code}", "1002"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.code", is("1002")))
			.andExpect(jsonPath("$.name", is("Kindle Paperwhite")));
	}

	@Test
	void shouldGetNotFoundWhenProductCodeNotExists() throws Exception {
		mockMvc.perform(get("/api/products/{code}", "NON_EXISTING_CODE")).andExpect(status().isNotFound());
	}

}
