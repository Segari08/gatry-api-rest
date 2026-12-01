package com.gatry.api.dto;

/**
 * Representa la respuesta de las operaciones de autenticación.
 */
public class AuthResponse {

    private String mensaje;
    private String nombreUsuario;
    private String nombreRol;

    public AuthResponse() {
    }

    public AuthResponse(String mensaje, String nombreUsuario, String nombreRol) {
        this.mensaje = mensaje;
        this.nombreUsuario = nombreUsuario;
        this.nombreRol = nombreRol;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }
}
