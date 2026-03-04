package kg.devcats.paysystem.paysystemaggregatorapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
@ComponentScan(basePackages = {
    "kg.devcats.paysystem.paysystemaggregatorapi",
    "kg.devcats.paysystem.paysystemcore"
})
@EnableJpaRepositories(basePackages = "kg.devcats.paysystem.paysystemcore.persistence.repository")
@EntityScan(basePackages = "kg.devcats.paysystem.paysystemcore.persistence.entity")
public class PaysystemAggregatorApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaysystemAggregatorApiApplication.class, args);
    }

}
