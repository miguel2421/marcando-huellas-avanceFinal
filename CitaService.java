package com.example.huellas.service;

import com.example.huellas.modelo.Cita;
import com.example.huellas.modelo.Servicio;
import com.example.huellas.modelo.Usuario;
import com.example.huellas.repository.CitaRepository;
import com.example.huellas.repository.ServicioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class CitaService {

    private static final String CANCELADA = "Cancelada";
    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final CitaRepository citaRepository;
    private final ServicioRepository servicioRepository;

    public CitaService(CitaRepository citaRepository, ServicioRepository servicioRepository) {
        this.citaRepository = citaRepository;
        this.servicioRepository = servicioRepository;
    }

    public record Disponibilidad(boolean atiende, boolean usaHora, String mensaje,
                                 List<String> horasLibres, int cuposRestantes) {
    }

    private record Regla(boolean atiendeDomingo, boolean usaHora,
                         LocalTime apertura, LocalTime cierre, int cupos) {
    }

    private Regla reglaDe(Servicio servicio) {
        String n = servicio.getNombreServicio().toLowerCase();
        if (n.contains("veterin")) {
            return new Regla(false, true, LocalTime.of(8, 0), LocalTime.of(20, 0), 0);
        }
        if (n.contains("spa") || n.contains("bañ")) {
            return new Regla(false, true, LocalTime.of(9, 0), LocalTime.of(18, 0), 0);
        }
        if (n.contains("hospedaje")) {
            return new Regla(true, false, null, null, 20);
        }
        return new Regla(false, false, null, null, 0);
    }

    @Transactional(readOnly = true)
    public Disponibilidad disponibilidad(String servicioNombre, LocalDate fecha) {
        Servicio servicio = servicioRepository.findFirstByNombreServicioIgnoreCase(servicioNombre)
                .orElseThrow(() -> new IllegalArgumentException("Servicio no encontrado: " + servicioNombre));
        Regla regla = reglaDe(servicio);

        if (fecha == null) {
            return new Disponibilidad(false, regla.usaHora(), "Elige una fecha.", List.of(), 0);
        }
        if (fecha.isBefore(LocalDate.now())) {
            return new Disponibilidad(false, regla.usaHora(),
                    "No se puede reservar en una fecha pasada.", List.of(), 0);
        }
        if (fecha.getDayOfWeek() == DayOfWeek.SUNDAY && !regla.atiendeDomingo()) {
            return new Disponibilidad(false, regla.usaHora(),
                    "Este servicio no atiende los domingos. Elige otro día.", List.of(), 0);
        }

        List<Cita> citasDelDia = citaRepository
                .findByServicio_IdServicioAndFechaAndEstadoCitaNot(servicio.getIdServicio(), fecha, CANCELADA);

        if (regla.cupos() > 0) {
            int restantes = regla.cupos() - citasDelDia.size();
            if (restantes <= 0) {
                return new Disponibilidad(false, false,
                        "No quedan cupos para ese día. Elige otra fecha.", List.of(), 0);
            }
            return new Disponibilidad(true, false,
                    "Cupos disponibles ese día: " + restantes + " de " + regla.cupos() + ".",
                    List.of(), restantes);
        }

        if (regla.usaHora()) {
            List<LocalTime> ocupadas = new ArrayList<>();
            for (Cita c : citasDelDia) {
                if (c.getHora() != null) {
                    ocupadas.add(c.getHora().withMinute(0).withSecond(0).withNano(0));
                }
            }
            List<String> libres = new ArrayList<>();
            LocalTime ahora = LocalTime.now();
            for (LocalTime h = regla.apertura(); h.isBefore(regla.cierre()); h = h.plusHours(1)) {
                boolean pasada = fecha.equals(LocalDate.now()) && !h.isAfter(ahora);
                if (!ocupadas.contains(h) && !pasada) {
                    libres.add(h.format(HORA_FMT));
                }
            }
            if (libres.isEmpty()) {
                return new Disponibilidad(false, true,
                        "No quedan horarios libres para ese día. Elige otra fecha.", List.of(), 0);
            }
            return new Disponibilidad(true, true, "", libres, 0);
        }

        return new Disponibilidad(true, false, "", List.of(), 0);
    }

    public Cita reservarServicio(Usuario usuario, String servicioNombre,
                                 LocalDate fecha, LocalTime hora) {
        Servicio servicio = servicioRepository.findFirstByNombreServicioIgnoreCase(servicioNombre)
                .orElseThrow(() -> new IllegalArgumentException("Servicio no encontrado: " + servicioNombre));

        Disponibilidad d = disponibilidad(servicioNombre, fecha);
        if (!d.atiende()) {
            throw new IllegalArgumentException(d.mensaje());
        }

        LocalTime horaGuardada = null;
        if (d.usaHora()) {
            if (hora == null) {
                throw new IllegalArgumentException("Debes elegir una hora para este servicio.");
            }
            if (!d.horasLibres().contains(hora.format(HORA_FMT))) {
                throw new IllegalArgumentException(
                        "Esa hora ya está reservada o está fuera del horario de atención.");
            }
            horaGuardada = hora.withSecond(0).withNano(0);
        }

        Cita cita = new Cita();
        cita.setUsuario(usuario);
        cita.setServicio(servicio);
        cita.setTipoCita("Servicio");
        cita.setFecha(fecha);
        cita.setHora(horaGuardada);
        cita.setEstadoCita("Pendiente");
        return citaRepository.save(cita);
    }

    @Transactional(readOnly = true)
    public List<Cita> listar() {
        return citaRepository.findAll();
    }

    /** Reservas del usuario (por correo), la más reciente primero. */
    @Transactional(readOnly = true)
    public List<Cita> listarPorCorreo(String correo) {
        return citaRepository.findByUsuario_CorreoIgnoreCaseOrderByFechaDescHoraDesc(correo);
    }

    /** Todas las reservas del sistema (solo para ADMIN), la más reciente primero. */
    @Transactional(readOnly = true)
    public List<Cita> listarTodasOrdenadas() {
        return citaRepository.findAllByOrderByFechaDescHoraDesc();
    }

    /** Un usuario solo puede cancelar sus propias reservas; el ADMIN puede cancelar cualquiera. */
    public void cancelar(Integer idCita, String correo, boolean esAdmin) {
        Cita c = citaRepository.findById(idCita)
                .orElseThrow(() -> new IllegalArgumentException("La reserva no existe."));
        if (!esAdmin && !c.getUsuario().getCorreo().equalsIgnoreCase(correo)) {
            throw new IllegalArgumentException("No puedes cancelar la reserva de otra persona.");
        }
        c.setEstadoCita(CANCELADA);
        citaRepository.save(c);
    }

    @Transactional(readOnly = true)
    public int contar() {
        return (int) citaRepository.count();
    }

    public void cambiarEstado(Integer idCita, String nuevoEstado) {
        Cita c = citaRepository.findById(idCita)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada: " + idCita));
        c.setEstadoCita(nuevoEstado);
        citaRepository.save(c);
    }

    public void eliminar(Integer idCita) {
        citaRepository.deleteById(idCita);
    }
}