package com.it355.festival;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ulazna tačka aplikacije za upravljanje muzičkim festivalom.
 *
 * <p>Aplikacija je realizovana kao Spring Boot MVC aplikacija. Umesto baze podataka
 * koristi se application scope — podaci se čuvaju u memoriji, u bean-ovima koji žive
 * koliko i sam ServletContext.</p>
 */
@SpringBootApplication
public class FestivalApplication {

    public static void main(String[] args) {
        SpringApplication.run(FestivalApplication.class, args);
    }
}
