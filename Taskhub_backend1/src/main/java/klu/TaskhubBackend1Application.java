package klu;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import klu.service.JWTService;

@SpringBootApplication
public class TaskhubBackend1Application implements CommandLineRunner {

	@Autowired
	private JWTService jwtService;

	public static void main(String[] args) {
		SpringApplication.run(TaskhubBackend1Application.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		String testToken = jwtService.generateToken("admin@example.com", 1, 1);
		System.out.println("==================================================================");
		System.out.println("GENERATED TEST JWT TOKEN ON STARTUP:");
		System.out.println(testToken);
		System.out.println("==================================================================");
	}
}
