package org.etudiantsci.adapters;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class EtudiantsCiApplication {

    public static void main(String[] args) {
        SpringApplication.run(EtudiantsCiApplication.class, args);
    }
}
