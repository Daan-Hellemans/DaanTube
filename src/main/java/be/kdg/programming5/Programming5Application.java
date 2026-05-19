package be.kdg.programming5;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableCaching
@EnableAsync
public class Programming5Application {

    public static void main(String[] args) {
        SpringApplication.run(Programming5Application.class, args);
    }

}

