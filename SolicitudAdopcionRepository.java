package com.example.huellas.repository;
import com.example.huellas.modelo.SolicitudAdopcion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SolicitudAdopcionRepository extends JpaRepository<SolicitudAdopcion, Integer> {
    List<SolicitudAdopcion> findByUsuario_IdUsuarios(Integer idUsuarios);
}