package com.example.huellas.modelo;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "MASCOTA")
public class Mascota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mascota")
    private Integer idMascota;

    @Column(name = "nombre", nullable = false, length = 40)
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 40, message = "El nombre debe tener entre 2 y 40 caracteres")
    private String nombre;

    @Column(name = "especie", length = 30)
    @NotBlank(message = "La especie es obligatoria")
    private String especie;

    @Column(name = "raza", length = 40)
    private String raza;

    @Column(name = "edad", length = 20)
    @NotBlank(message = "La edad es obligatoria")
    private String edad;

    @Column(name = "sexo", length = 10)
    @NotBlank(message = "El sexo es obligatorio")
    private String sexo;

    @Column(name = "estado", length = 20)
    private String estado;

    @Column(name = "caracteristicas", length = 255)
    @Size(max = 255, message = "Máximo 255 caracteres")
    private String caracteristicas;

    @Column(name = "historia", columnDefinition = "TEXT")
    private String historia;

    @Column(name = "imagen_url", length = 255)
    private String imagenUrl;

    public Mascota() {
    }

    public Mascota(Integer idMascota, String nombre, String especie, String raza, String edad, String sexo,
               String estado, String caracteristicas, String historia, String imagenUrl) {
        this.idMascota = idMascota;
        this.nombre = nombre;
        this.especie = especie;
        this.raza = raza;
        this.edad = edad;
        this.sexo = sexo;
        this.estado = estado;
        this.caracteristicas = caracteristicas;
        this.historia = historia;
        this.imagenUrl = imagenUrl;
    }

    public Integer getIdMascota() {
        return idMascota;
    }

    public void setIdMascota(Integer idMascota) {
        this.idMascota = idMascota;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public String getEdad() {
        return edad;
    }

    public void setEdad(String edad) {
        this.edad = edad;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCaracteristicas() {
        return caracteristicas;
    }

    public void setCaracteristicas(String caracteristicas) {
        this.caracteristicas = caracteristicas;
    }

    public String getHistoria() {
        return historia;
    }

    public void setHistoria(String historia) {
        this.historia = historia;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }
}