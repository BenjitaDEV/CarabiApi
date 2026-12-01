package com.example.carabinerosapi.config;

import com.example.carabinerosapi.model.Material;
import com.example.carabinerosapi.repository.MaterialRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Carga los materiales de ejemplo la primera vez que arranca el servidor
@Component
public class DataInitializer implements CommandLineRunner {

    private final MaterialRepository materiales;

    public DataInitializer(MaterialRepository materiales) {
        this.materiales = materiales;
    }

    @Override
    public void run(String... args) {
        if (materiales.count() == 0) {
            materiales.saveAll(List.of(
                    new Material("Derecho Penal Policial", "Unidad 1: Marco Legal",
                            "Manual de Procedimientos en Flagrancia", "Lectura PDF"),
                    new Material("Derecho Penal Policial", "Unidad 1: Marco Legal",
                            "Guía Práctica de Actas Policiales", "Guía"),
                    new Material("Administración de Seguridad", "Unidad 2: Gestión Operativa",
                            "Presentación Estrategia Prevención", "Presentación PPT")
            ));
        }
    }
}
