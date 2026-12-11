package com.cesur.taller.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cliente")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoCliente tipo;

    @Column(name = "fecha_alta")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaAlta;

    @Column(name = "persona_contacto", nullable = false)
    private String personaContacto;

    @Column(name = "telefono_contacto")
    private String telefonoContacto;

    @Column(name = "ultima_cita")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate ultimaCita;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Cita> citas = new ArrayList<>();

    public Cliente() {
    }

    public Cliente(String nombre, TipoCliente tipo, LocalDate fechaAlta,
                   String personaContacto, String telefonoContacto, LocalDate ultimaCita) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.fechaAlta = fechaAlta;
        this.personaContacto = personaContacto;
        this.telefonoContacto = telefonoContacto;
        this.ultimaCita = ultimaCita;
    }

    public void addCita(Cita cita) {
        citas.add(cita);
        cita.setCliente(this);
    }

    public void removeCita(Cita cita) {
        citas.remove(cita);
        cita.setCliente(null);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoCliente getTipo() {
        return tipo;
    }

    public void setTipo(TipoCliente tipo) {
        this.tipo = tipo;
    }

    public LocalDate getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(LocalDate fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public String getPersonaContacto() {
        return personaContacto;
    }

    public void setPersonaContacto(String personaContacto) {
        this.personaContacto = personaContacto;
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }

    public void setTelefonoContacto(String telefonoContacto) {
        this.telefonoContacto = telefonoContacto;
    }

    public LocalDate getUltimaCita() {
        return ultimaCita;
    }

    public void setUltimaCita(LocalDate ultimaCita) {
        this.ultimaCita = ultimaCita;
    }

    public List<Cita> getCitas() {
        return citas;
    }

    public void setCitas(List<Cita> citas) {
        this.citas = citas;
    }
}