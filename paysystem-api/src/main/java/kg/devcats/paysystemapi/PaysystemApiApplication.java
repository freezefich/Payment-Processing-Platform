package kg.devcats.paysystemapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class PaysystemApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(PaysystemApiApplication.class, args);
	}

}
