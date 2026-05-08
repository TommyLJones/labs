package com.fortytwotalents.trainings.modulith.marketplace.orders.web;

import com.fortytwotalents.trainings.modulith.marketplace.TestcontainersConfiguration;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.ApplicationModuleTest.BootstrapMode;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.MOCK;

@ApplicationModuleTest(mode = BootstrapMode.DIRECT_DEPENDENCIES, webEnvironment = MOCK,
		classes = TestcontainersConfiguration.class)
@AutoConfigureMockMvc
class OrderRestControllerDirectDepsTests {

	@Autowired
	MockMvcTester mockMvcTester;

	@Test
	void placesOrder_usingRealCatalogApi() throws Exception {
		MvcTestResult testResult = mockMvcTester.post()
			.uri("/api/orders")
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{
					    "customer": {
					        "name": "Tim Berners-Lee",
					        "email": "tim@w3.org",
					        "phone": "9811122288"
					   },
					    "deliveryAddress": "CERN, Geneva, Switzerland",
					    "item":{
					            "code": "1002",
					            "name": "Kindle Paperwhite",
					            "price": 139.99,
					            "quantity": 2
					    }
					}
					""")
			.exchange();

		Assertions.assertThat(testResult).hasStatus(HttpStatus.CREATED);
	}

}
