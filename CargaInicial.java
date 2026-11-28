package com.example.huellas;

import com.example.huellas.modelo.Mascota;
import com.example.huellas.repository.MascotaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@Order(3)
public class CargaInicial implements CommandLineRunner {

    private final MascotaRepository repository;

    public CargaInicial(MascotaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
            m("Bobby", "Perro", "Macho", "1 Año", "Mediano (14 kg) · Vacunado y Esterilizado",
              "Fue rescatado en Surco. Le encanta socializar con otros perritos y es sumamente dulce con los niños.", "perro1.jpg"),
            m("Luna", "Gato", "Hembra", "8 Meses", "Pequeño (3 kg) · Desparasitada y sin pulgas",
              "Rescatada de un tejado alto. Es súper independiente y le fascina acurrucarse en mantas suaves.", "gato1.jpg"),
            m("Rocky", "Perro", "Macho", "2 Años", "Grande (25 kg) · Al día con vacunas",
              "Rescatado de una fábrica. Es un excelente guardián y sabe responder de forma perfecta a órdenes de obediencia básica.", "perro2.jpg"),
            m("Mia", "Gato", "Hembra", "1 Año", "Pequeño (4 kg) · Esterilizada y sana",
              "Es una gatita extremadamente mimosa. Adora estar en el regazo de las personas y ronronea al menor contacto físico.", "gato2.jpg"),
            m("Toby", "Perro", "Macho", "3 Años", "Mediano (16 kg) · Vacunado y desparasitado",
              "Toby es un caballero de cuatro patas. Le gusta caminar con serenidad y es la compañía perfecta para personas mayores.", "perro3.jpg"),
            m("Bella", "Perro", "Hembra", "6 Meses", "Pequeño (7 kg) · Vacunas iniciales completas",
              "Es una cachorrita traviesa y muy alegre. Necesita paciencia y mucho cariño para continuar con su educación en casa.", "perro4.jpg"),
            m("Simba", "Gato", "Macho", "2 Años", "Mediano (5 kg) · Castrado y vacunado",
              "Simba fue rescatado en Magdalena. Es un gatito tímido al inicio, pero una vez que entra en confianza, es el más fiel seguidor.", "gato3.jpg"),
            m("Coco", "Perro", "Macho", "1.5 Años", "Pequeño (9 kg) · Al día con antipulgas",
              "Coco tiene una energía maravillosa. Le encanta saltar a los brazos y es el compañero ideal para salir a trotar por las mañanas.", "perro5.jpg"),
            m("Lola", "Perro", "Hembra", "4 Años", "Grande (28 kg) · Esterilizada y con microchip",
              "Lola fue rescatada de las calles. Es súper tranquila, no ladra por gusto y ya está completamente acostumbrada a vivir dentro de un hogar.", "perro6.jpg"),
            m("Pelusa", "Gato", "Hembra", "1.2 Años", "Pequeño (4.2 kg) · Esterilizada y cepillada",
              "Pelusa requiere cuidados en su hermoso pelaje largo. Es una reina en la casa y ama ronronear mientras descansa junto a su humano.", "gato4.jpg"),
            m("Zeus", "Perro", "Macho", "5 Años", "Grande (32 kg) · Vacunas e inmunizaciones al día",
              "Zeus es un abuelito de alma joven. Le fascina echarse en el pasto y es sumamente protector con toda la familia.", "perro7.jpg"),
            m("Mora", "Perro", "Hembra", "9 Meses", "Mediano (12 kg) · Esterilizada recientemente",
              "Mora es una perrita mestiza súper enérgica. Es ideal para deportistas o familias que salgan seguido de excursión.", "perro8.jpg")
        ));
    }

    private Mascota m(String nombre, String especie, String sexo, String edad,
                      String caracteristicas, String historia, String imagen) {
        return new Mascota(null, nombre, especie, "Mestizo", edad, sexo,
                "Disponible", caracteristicas, historia, imagen);
    }
}