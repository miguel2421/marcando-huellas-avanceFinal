package com.example.huellas.service;

import com.example.huellas.modelo.Servicio;
import com.example.huellas.modelo.Categoria;
import com.example.huellas.repository.CategoriaRepository;
import com.example.huellas.repository.ServicioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ServicioService {

    private final ServicioRepository repository;
    private final CategoriaRepository categoriaRepository;

    public ServicioService(ServicioRepository repository, CategoriaRepository categoriaRepository) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
    }

    /** El formulario envía solo el id de la categoría; aquí se resuelve la entidad (o null si no eligió). */
    private Categoria resolverCategoria(Categoria enviada) {
        if (enviada == null || enviada.getIdCategoria() == null) {
            return null;
        }
        return categoriaRepository.findById(enviada.getIdCategoria()).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Servicio> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public int contar() {
        return (int) repository.count();
    }

    @Transactional(readOnly = true)
    public Servicio buscarPorNombre(String nombre) {
        if (nombre == null) {
            return null;
        }
        return repository.findFirstByNombreServicioIgnoreCase(nombre).orElse(null);
    }

    @Transactional(readOnly = true)
    public Servicio buscarPorId(Integer id) {
        return repository.findById(id).orElse(null);
    }

    public Servicio agregar(Servicio servicio) {
        servicio.setIdServicio(null);
        servicio.setCategoria(resolverCategoria(servicio.getCategoria()));
        if (servicio.getImagenUrl() == null || servicio.getImagenUrl().isBlank()) {
            servicio.setImagenUrl("placeholder.jpg");
        }
        return repository.save(servicio);
    }

    public Servicio actualizar(Integer id, Servicio datos) {
        Servicio actual = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado: " + id));
        actual.setNombreServicio(datos.getNombreServicio());
        actual.setDescripcion(datos.getDescripcion());
        actual.setPrecio(datos.getPrecio());
        actual.setHorario(datos.getHorario());
        actual.setImagenUrl(datos.getImagenUrl());
        actual.setCategoria(resolverCategoria(datos.getCategoria()));
        return repository.save(actual);
    }

    public void eliminar(Integer id) {
        repository.deleteById(id);
    }
}