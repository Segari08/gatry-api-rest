package com.gatry.api.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.gatry.api.dto.AuthResponse;
import com.gatry.api.dto.LoginRequest;
import com.gatry.api.dto.RegistroRequest;
import com.gatry.api.model.Rol;
import com.gatry.api.model.Usuario;
import com.gatry.api.repository.RolRepository;
import com.gatry.api.repository.UsuarioRepository;

/**
 * Contiene la lógica de registro y autenticación de usuarios.
 */
@Service
@Transactional
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();

    }

    /**
     * Registra un nuevo usuario con el rol CLIENTE.
     */
    public AuthResponse registrar(RegistroRequest request) {

        // Comprueba que el nombre de usuario no esté registrado.
        if (usuarioRepository.existsByNombreUsuario(
                request.getNombreUsuario())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El nombre de usuario ya está registrado"
            );
        }

        // Busca el rol CLIENTE para asignarlo automáticamente.
        Rol rolCliente = rolRepository.findByNombreRol("CLIENTE")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "El rol CLIENTE no está configurado"
                ));

        // Construye el nuevo usuario.
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(request.getNombreUsuario());

        // Cifra la contraseña antes de almacenarla.
        usuario.setContrasena(
                passwordEncoder.encode(request.getContrasena())
        );

        usuario.setRol(rolCliente);
        usuario.setEstado("ACTIVO");

        // Guarda el usuario en la base de datos.
        usuarioRepository.save(usuario);

        return new AuthResponse(
                "Usuario registrado correctamente",
                usuario.getNombreUsuario(),
                rolCliente.getNombreRol()
        );
    }

    /**
     * Valida las credenciales para iniciar sesión.
     */
    @Transactional(readOnly = true)
    public AuthResponse iniciarSesion(LoginRequest request) {

        // Busca el usuario por su nombre.
        Usuario usuario = usuarioRepository
                .findByNombreUsuario(request.getNombreUsuario())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Credenciales incorrectas"
                ));

        // Compara la contraseña ingresada con el hash almacenado.
        if (!passwordEncoder.matches(
                request.getContrasena(),
                usuario.getContrasena())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales incorrectas"
            );
        }

        // Comprueba que la cuenta esté activa.
        if (!"ACTIVO".equalsIgnoreCase(usuario.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La cuenta no está activa"
            );
        }

        return new AuthResponse(
                "Autenticación exitosa",
                usuario.getNombreUsuario(),
                usuario.getRol().getNombreRol()
        );
    }
}
