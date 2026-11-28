package com.example.huellas.service;
import com.example.huellas.modelo.Mascota;
import com.example.huellas.repository.MascotaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class MascotaService {

    private final MascotaRepository repository;

    public MascotaService(MascotaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Mascota> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public int contar() {
        return (int) repository.count();
    }

    @Transactional(readOnly = true)
    public Mascota buscarPorNombre(String nombre) {
        if (nombre != null) {
            return repository.findFirstByNombreIgnoreCase(nombre)
                    .orElseGet(this::primera);
        }
        return primera();
    }

    @Transactional(readOnly = true)
    public Mascota buscarPorId(Integer id) {
        return repository.findById(id).orElse(null);
    }

    public Mascota agregar(Mascota mascota) {
        mascota.setIdMascota(null);
        if (mascota.getEstado() == null || mascota.getEstado().isBlank()) {
            mascota.setEstado("Disponible");
        }
        if (mascota.getImagenUrl() == null || mascota.getImagenUrl().isBlank()) {
            mascota.setImagenUrl("placeholder.jpg");
        }
        return repository.save(mascota);
    }

    public Mascota actualizar(Integer id, Mascota datos) {
        Mascota actual = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mascota no encontrada: " + id));
        actual.setNombre(datos.getNombre());
        actual.setEspecie(datos.getEspecie());
        actual.setRaza(datos.getRaza());
        actual.setEdad(datos.getEdad());
        actual.setSexo(datos.getSexo());
        actual.setEstado(datos.getEstado());
        actual.setCaracteristicas(datos.getCaracteristicas());
        actual.setHistoria(datos.getHistoria());
        actual.setImagenUrl(datos.getImagenUrl());
        return repository.save(actual);
    }

    public void eliminar(Integer id) {
        repository.deleteById(id);
    }

    private Mascota primera() {
        return repository.findAll().stream().findFirst().orElse(null);
    }
}