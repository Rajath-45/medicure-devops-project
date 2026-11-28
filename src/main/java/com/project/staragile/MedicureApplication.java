package com.project.staragile;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MedicureApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedicureApplication.class, args);
    }

    @Bean
    public CommandLineRunner loadSampleDoctors(MedicureRepository repository) {
        return args -> {

            repository.save(new Doctor(
                "DOC101",
                "Rajesh",
                "Cardiologist",
                "10 Years"
            ));

            repository.save(new Doctor(
                "DOC102",
                "Priya",
                "Dermatologist",
                "8 Years"
            ));

            repository.save(new Doctor(
                "DOC103",
                "Arun",
                "Neurologist",
                "12 Years"
            ));

            repository.save(new Doctor(
                "DOC104",
                "Sneha",
                "Pediatrician",
                "6 Years"
            ));

            repository.save(new Doctor(
                "DOC105",
                "Kiran",
                "Orthopedic",
                "15 Years"
            ));

            System.out.println("Sample doctor records loaded successfully!");
        };
    }
}
