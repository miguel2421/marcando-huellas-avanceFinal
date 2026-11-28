package com.example.huellas;

import com.example.huellas.modelo.Categoria;
import com.example.huellas.modelo.Servicio;
import com.example.huellas.repository.CategoriaRepository;
import com.example.huellas.repository.ServicioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

@Component
@Order(3)
public class CargaInicialServicios implements CommandLineRunner {

    private final ServicioRepository repository;
    private final CategoriaRepository categoriaRepository;

    public CargaInicialServicios(ServicioRepository repository, CategoriaRepository categoriaRepository) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
    }

    private Categoria categoria(String nombre, String descripcion) {
        return categoriaRepository.findByNombreIgnoreCase(nombre)
                .orElseGet(() -> categoriaRepository.save(new Categoria(null, nombre, descripcion)));
    }

    @Override
    public void run(String... args) {
        Categoria salud = categoria("Salud", "Atención médica y bienestar de las mascotas");
        Categoria estetica = categoria("Estética", "Baño, corte y cuidado del pelaje");
        Categoria alojamiento = categoria("Alojamiento", "Hospedaje y cuidado por días");

        if (repository.count() > 0) {
            return;
        }
        List<Servicio> servicios = List.of(
            new Servicio(null, "Atención Veterinaria",
                "Consulta médica preventiva, chequeos de salud, vacunas esenciales y orientación nutricional dictados por profesionales colegiados.",
                new BigDecimal("40.00"), "09:00 a 18:00", "servicio1.jpg"),
            new Servicio(null, "Baño y Spa",
                "Baños medicados, corte de pelo según la raza, limpieza de oídos, corte de uñas y perfumado para que luzcan y huelan espectacular.",
                new BigDecimal("30.00"), "09:00 a 18:00", "servicio2.jpg"),
            new Servicio(null, "Hospedaje Canino",
                "¿Sales de viaje? Déjalos con nosotros. Contamos con amplios espacios recreativos, alimentación premium y supervisión veterinaria las 24 horas.",
                new BigDecimal("25.00"), "Atención las 24 horas", "servicio3.jpg")
        );
        servicios.get(0).setCategoria(salud);
        servicios.get(1).setCategoria(estetica);
        servicios.get(2).setCategoria(alojamiento);
        repository.saveAll(servicios);
    }
}