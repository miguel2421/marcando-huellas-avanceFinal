package com.example.huellas.repository;

import com.example.huellas.modelo.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Integer> {

    List<Cita> findByUsuario_IdUsuarios(Integer idUsuarios);

    List<Cita> findByUsuario_CorreoIgnoreCaseOrderByFechaDescHoraDesc(String correo);

    List<Cita> findAllByOrderByFechaDescHoraDesc();

    List<Cita> findByServicio_IdServicioAndFechaAndEstadoCitaNot(Integer idServicio, LocalDate fecha, String estadoCita);

    long countByServicio_IdServicioAndFechaAndEstadoCitaNot(Integer idServicio, LocalDate fecha, String estadoCita);
}