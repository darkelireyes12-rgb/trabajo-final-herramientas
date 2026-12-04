package com.example.demo;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Requiere MySQL en ejecución: se deshabilita para que `mvnw test` corra sin base de datos.
@Disabled("Requiere MySQL levantado (prueba de integración)")
@SpringBootTest
class DemoApplicationTests {

	@Test
	void contextLoads() {
	}

}
