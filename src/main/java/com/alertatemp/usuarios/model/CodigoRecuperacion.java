package com.alertatemp.usuarios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

// código de 6 dígitos para recuperar la contraseña
// vence a los 10 minutos, sirve una sola vez y acepta máximo 5 intentos
@Entity
@Table(name = "codigos_recuperacion")
public class CodigoRecuperacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String usuario;

    @Column(nullable = false, length = 6)
    private String codigo;

    @Column(nullable = false)
    private Instant expiraEn;

    @Column(nullable = false)
    private boolean usado = false;

    @Column(nullable = false)
    private int intentos = 0;

    public CodigoRecuperacion() {
    }

    public CodigoRecuperacion(String usuario, String codigo, Instant expiraEn) {
        this.usuario = usuario;
        this.codigo = codigo;
        this.expiraEn = expiraEn;
    }

    public boolean vencido(Instant ahora) { return !ahora.isBefore(expiraEn); }

    public Long getId() { return id; }
    public String getUsuario() { return usuario; }
    public String getCodigo() { return codigo; }
    public Instant getExpiraEn() { return expiraEn; }
    public boolean isUsado() { return usado; }
    public void setUsado(boolean usado) { this.usado = usado; }
    public int getIntentos() { return intentos; }
    public void setIntentos(int intentos) { this.intentos = intentos; }
}
