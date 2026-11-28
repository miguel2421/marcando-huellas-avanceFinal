package com.example.huellas.repository;
import com.example.huellas.modelo.Mascota;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MascotaRepository extends JpaRepository<Mascota, Integer> {
    Optional<Mascota> findFirstByNombreIgnoreCase(String nombre);
}