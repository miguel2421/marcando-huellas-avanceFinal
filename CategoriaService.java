package com.example.huellas.service;

import com.example.huellas.modelo.Categoria;
import com.example.huellas.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorId(Integer id) {
        return repository.findById(id).orElse(null);
    }

    /** true si ya existe otra categoría (distinta de {@code idActual}) con ese nombre. */
    @Transactional(readOnly = true)
    public boolean nombreEnUso(String nombre, Integer idActual) {
        return repository.findByNombreIgnoreCase(nombre)
                .map(c -> !c.getIdCategoria().equals(idActual))
                .orElse(false);
    }

    public Categoria guardar(Categoria categoria) {
        if (categoria.getIdCategoria() == null) {
            return repository.save(categoria);
        }
        Categoria actual = repository.findById(categoria.getIdCategoria())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + categoria.getIdCategoria()));
        actual.setNombre(categoria.getNombre());
        actual.setDescripcion(categoria.getDescripcion());
        return repository.save(actual);
    }

    public void eliminar(Integer id) {
        repository.deleteById(id);
    }
}
