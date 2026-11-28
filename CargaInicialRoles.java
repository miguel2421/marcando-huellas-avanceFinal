package com.example.huellas;

import com.example.huellas.modelo.Rol;
import com.example.huellas.repository.RolRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class CargaInicialRoles implements CommandLineRunner {

    private final RolRepository repository;

    public CargaInicialRoles(RolRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.findByNombreRol("ADMIN").isEmpty()) {
            repository.save(new Rol(null, "ADMIN", "Personal que administra el refugio"));
        }
        if (repository.findByNombreRol("USER").isEmpty()) {
            // Bases de datos anteriores tenían el rol ADOPTANTE: se renombra a USER conservando a sus usuarios.
            Rol rol = repository.findByNombreRol("ADOPTANTE")
                    .orElseGet(() -> new Rol(null, "USER", null));
            rol.setNombreRol("USER");
            rol.setDescripcion("Cliente que adopta, reserva servicios y consulta sus reservas");
            repository.save(rol);
        }
    }
}
