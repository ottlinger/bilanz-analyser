package de.aikiit.bilanzanalyser;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class WebAppApplicationTests {

	@Test
	void ensureContextLoads() {
		// ensure that the context loads successfully
	}

}
