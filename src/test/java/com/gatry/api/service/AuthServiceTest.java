package com.gatry.api.service;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import org.springframework.web.server.ResponseStatusException;

import com.gatry.api.dto.AuthResponse;
import com.gatry.api.dto.LoginRequest;
import com.gatry.api.model.Rol;
import com.gatry.api.model.Usuario;
import com.gatry.api.repository.RolRepository;
import com.gatry.api.repository.UsuarioRepository;

import com.gatry.api.service.AuthService;

import org.mockito.ArgumentCaptor;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.gatry.api.dto.RegistroRequest;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @InjectMocks
    private AuthService authService;

    private Usuario usuario;

    @BeforeEach
    void configurar() {
        Rol rol = new Rol();
        rol.setNombreRol("CLIENTE");

        usuario = new Usuario();
        usuario.setNombreUsuario("cliente_prueba");
        usuario.setContrasena(
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                        .encode("GatryPrueba2026")
        );
        usuario.setEstado("ACTIVO");
        usuario.setRol(rol);
    }

    @Test
    void iniciarSesionConCredencialesCorrectas() {

        LoginRequest request = new LoginRequest();
        request.setNombreUsuario("cliente_prueba");
        request.setContrasena("GatryPrueba2026");

        when(usuarioRepository.findByNombreUsuario("cliente_prueba"))
                .thenReturn(Optional.of(usuario));

        AuthResponse respuesta = authService.iniciarSesion(request);

        assertEquals("Autenticación exitosa", respuesta.getMensaje());
        assertEquals("cliente_prueba", respuesta.getNombreUsuario());
        assertEquals("CLIENTE", respuesta.getNombreRol());
    }

    @Test
    void rechazarContrasenaIncorrecta() {

        LoginRequest request = new LoginRequest();
        request.setNombreUsuario("cliente_prueba");
        request.setContrasena("Incorrecta2026");

        when(usuarioRepository.findByNombreUsuario("cliente_prueba"))
                .thenReturn(Optional.of(usuario));

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> authService.iniciarSesion(request)
        );

        assertEquals(401, excepcion.getStatusCode().value());
    }

    @Test
    void registrarUsuarioComoClienteConContrasenaCifrada() {

        RegistroRequest request = new RegistroRequest();
        request.setNombreUsuario("nuevo_cliente");
        request.setContrasena("GatryPrueba2026");

        Rol rolCliente = new Rol();
        rolCliente.setNombreRol("CLIENTE");

        when(usuarioRepository.existsByNombreUsuario("nuevo_cliente"))
                .thenReturn(false);

        when(rolRepository.findByNombreRol("CLIENTE"))
                .thenReturn(Optional.of(rolCliente));

        authService.registrar(request);

        ArgumentCaptor<Usuario> captor =
                ArgumentCaptor.forClass(Usuario.class);

        verify(usuarioRepository).save(captor.capture());

        Usuario usuarioGuardado = captor.getValue();

        assertEquals("nuevo_cliente", usuarioGuardado.getNombreUsuario());
        assertEquals("CLIENTE", usuarioGuardado.getRol().getNombreRol());
        assertEquals("ACTIVO", usuarioGuardado.getEstado());

        assertEquals(false,
                "GatryPrueba2026".equals(usuarioGuardado.getContrasena()));

        assertEquals(true,
                new BCryptPasswordEncoder().matches(
                        "GatryPrueba2026",
                        usuarioGuardado.getContrasena()
                ));
    }
    @Test
    void rechazarRegistroDeUsuarioDuplicado() {

        RegistroRequest request = new RegistroRequest();
        request.setNombreUsuario("cliente_prueba");
        request.setContrasena("GatryPrueba2026");

        when(usuarioRepository.existsByNombreUsuario("cliente_prueba"))
                .thenReturn(true);

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> authService.registrar(request)
        );

        assertEquals(409, excepcion.getStatusCode().value());

        verify(usuarioRepository, never()).save(
                org.mockito.ArgumentMatchers.any(Usuario.class)
        );
    }
}
