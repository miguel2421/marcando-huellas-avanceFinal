package com.example.huellas.api;

import com.example.huellas.modelo.Cita;
import com.example.huellas.modelo.Servicio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Objetos que viajan por la API (nunca se expone la entidad Usuario con su contraseña). */
public final class ApiDtos {

    private ApiDtos() {
    }

    public record LoginRequest(String email, String password) {
    }

    public record TokenResponse(String token, String tipo, long expiraEnSegundos, String rol) {
    }

    public record ServicioDto(Integer id, String nombre, String descripcion, BigDecimal precio,
                              String horario, String categoria) {
        public static ServicioDto de(Servicio s) {
            return new ServicioDto(s.getIdServicio(), s.getNombreServicio(), s.getDescripcion(),
                    s.getPrecio(), s.getHorario(),
                    s.getCategoria() != null ? s.getCategoria().getNombre() : null);
        }
    }

    public record ReservaRequest(String servicio, LocalDate fecha, LocalTime hora) {
    }

    public record ReservaDto(Integer id, String servicio, LocalDate fecha, LocalTime hora,
                             String estado, String cliente) {
        public static ReservaDto de(Cita c) {
            return new ReservaDto(c.getIdCita(), c.getServicio().getNombreServicio(), c.getFecha(),
                    c.getHora(), c.getEstadoCita(), c.getUsuario().getCorreo());
        }
    }

    public record ErrorDto(String error) {
    }
}
