package com.example.huellas.repository;
import com.example.huellas.modelo.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ServicioRepository extends JpaRepository<Servicio, Integer> {
    Optional<Servicio> findFirstByNombreServicioIgnoreCase(String nombreServicio);
}