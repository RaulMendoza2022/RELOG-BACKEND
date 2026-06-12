package com.marcador.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "`PERSONAL`")
public class Personal {

    @Id
    @Column(name = "`DNI`")
    private Integer dni;

    @Column(name = "`APELLIDO`")
    private String apellido;

    @Column(name = "`NOMBRE`")
    private String nombre;

    @Column(name = "`ESTADO`")
    private String estado;

    public Integer getDni() {
        return dni;
    }

    public void setDni(Integer dni) {
        this.dni = dni;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
