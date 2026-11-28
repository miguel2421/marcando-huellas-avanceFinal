package com.example.huellas.service;
import com.example.huellas.modelo.Contacto;
import com.example.huellas.repository.ContactoRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ContactoService {

    private final ContactoRepository repository;

    public ContactoService(ContactoRepository repository) {
        this.repository = repository;
    }

    public Contacto guardar(Contacto contacto) {
        return repository.save(contacto);
    }

    public List<Contacto> listar() {
        return repository.findAll();
    }
}