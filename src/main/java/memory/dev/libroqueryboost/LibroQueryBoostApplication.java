package memory.dev.libroqueryboost;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@EnableKafka
@SpringBootApplication
public class LibroQueryBoostApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibroQueryBoostApplication.class, args);
    }

}
