package com.example.huellas.service;

import com.example.huellas.modelo.Mascota;
import com.example.huellas.modelo.SolicitudAdopcion;
import com.example.huellas.modelo.Usuario;
import com.example.huellas.repository.MascotaRepository;
import com.example.huellas.repository.SolicitudAdopcionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class SolicitudAdopcionService {

    private final SolicitudAdopcionRepository repository;
    private final MascotaRepository mascotaRepository;

    public SolicitudAdopcionService(SolicitudAdopcionRepository repository,
                                    MascotaRepository mascotaRepository) {
        this.repository = repository;
        this.mascotaRepository = mascotaRepository;
    }

    public SolicitudAdopcion registrar(Usuario usuario, String mascotaNombre) {
        Mascota mascota = mascotaRepository.findFirstByNombreIgnoreCase(mascotaNombre)
                .orElseThrow(() -> new IllegalArgumentException("Mascota no encontrada: " + mascotaNombre));

        SolicitudAdopcion solicitud = new SolicitudAdopcion();
        solicitud.setUsuario(usuario);
        solicitud.setMascota(mascota);
        solicitud.setFechaSolicitud(LocalDate.now());
        solicitud.setEstadoSolicitud("Pendiente");
        return repository.save(solicitud);
    }

    @Transactional(readOnly = true)
    public List<SolicitudAdopcion> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public int contar() {
        return (int) repository.count();
    }

    @Transactional(readOnly = true)
    public List<SolicitudAdopcion> listarPorUsuario(Integer idUsuario) {
        return repository.findByUsuario_IdUsuarios(idUsuario);
    }

    public void cambiarEstado(Integer idSolicitud, String nuevoEstado) {
        SolicitudAdopcion s = repository.findById(idSolicitud)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada: " + idSolicitud));
        s.setEstadoSolicitud(nuevoEstado);
        repository.save(s);
    }

    public void eliminar(Integer idSolicitud) {
        repository.deleteById(idSolicitud);
    }
}