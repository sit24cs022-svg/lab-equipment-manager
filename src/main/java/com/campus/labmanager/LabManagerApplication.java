package com.campus.labmanager;

import com.campus.labmanager.equipment.Equipment;
import com.campus.labmanager.equipment.EquipmentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LabManagerApplication {
    public static void main(String[] args) {
        SpringApplication.run(LabManagerApplication.class, args);
    }

    @Bean
    CommandLineRunner seedEquipment(EquipmentRepository equipmentRepository) {
        return args -> {
            if (equipmentRepository.count() == 0) {
                equipmentRepository.save(new Equipment("Digital Multimeter", "Electronics", "Lab A", 8));
                equipmentRepository.save(new Equipment("Arduino Starter Kit", "Electronics", "Lab A", 5));
                equipmentRepository.save(new Equipment("Safety Goggles", "Safety", "Storage 2", 20));
                equipmentRepository.save(new Equipment("Vernier Caliper", "Mechanical", "Lab B", 6));
            }
        };
    }
}
