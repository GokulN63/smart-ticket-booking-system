package com.smartticket.auth_service;

import com.smartticket.auth_service.integration.MySqlIntegrationTestBase;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class AuthServiceApplicationTests extends MySqlIntegrationTestBase {

	@Test
	void contextLoads() {
	}

}
