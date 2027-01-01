package com.erasm;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties="spring.datasource.url=${ERASM_TEST_URL}")
@org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable(named = "ERASM_TEST_URL", matches = "jdbc:mysql://(localhost|127.0.0.1):[0-9]+/erasm_qa_[a-z0-9_]+")
class ErasmApplicationTests {

	@Test
	void contextLoads() {
	}

}
