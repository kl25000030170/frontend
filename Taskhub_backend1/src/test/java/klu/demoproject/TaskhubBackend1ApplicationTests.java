package klu.demoproject;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;
import java.util.Map;

@SpringBootTest(classes = klu.TaskhubBackend1Application.class)
class TaskhubBackend1ApplicationTests {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void contextLoads() {
		try {
			System.out.println("====== START SCHEMA CHECK ======");
			List<Map<String, Object>> results = jdbcTemplate.queryForList("SELECT * FROM users LIMIT 1");
			if (!results.isEmpty()) {
				System.out.println("Columns in users table: " + results.get(0).keySet());
				System.out.println("Sample user data: " + results.get(0));
			} else {
				System.out.println("Users table is empty.");
			}
			System.out.println("====== END SCHEMA CHECK ======");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
