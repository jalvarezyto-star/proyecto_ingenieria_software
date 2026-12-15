package pe.unsa.autotaller.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.unsa.autotaller.dao.AuthTokenRepository;
import pe.unsa.autotaller.dao.RolRepository;
import pe.unsa.autotaller.dao.UsuarioRepository;
import pe.unsa.autotaller.dto.AuthResponse;
import pe.unsa.autotaller.dto.AuthMeResponse;
import pe.unsa.autotaller.dto.MecanicoResponse;
import pe.unsa.autotaller.dto.LoginRequest;
import pe.unsa.autotaller.dto.UsuarioCreateRequest;
import pe.unsa.autotaller.dto.UsuarioResponse;
import pe.unsa.autotaller.exception.ConflictException;
import pe.unsa.autotaller.exception.ResourceNotFoundException;
import pe.unsa.autotaller.model.AuthToken;
import pe.unsa.autotaller.model.Usuario;
import pe.unsa.autotaller.security.UsuarioPrincipal;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final AuthTokenRepository tokens;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarios, RolRepository roles, AuthTokenRepository tokens,
                       PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.tokens = tokens;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarios.findByCorreoIgnoreCase(request.correo().trim())
                .filter(Usuario::isActivo)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new org.springframework.security.authentication.BadCredentialsException(
                        "Credenciales incorrectas o usuario inactivo"));
        String value = UUID.randomUUID().toString();
        tokens.save(new AuthToken(value, usuario, Instant.now().plus(12, ChronoUnit.HOURS)));
        return new AuthResponse(value, usuario.getNombre(), usuario.getRol().getNombre());
    }

    @Transactional
    public UsuarioResponse crear(UsuarioCreateRequest request) {
        if (usuarios.existsByCorreoIgnoreCase(request.correo().trim())) {
            throw new ConflictException("El correo ya está registrado");
        }
        var rol = roles.findById(request.rolId())
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado: " + request.rolId()));
        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setCorreo(request.correo().trim().toLowerCase(java.util.Locale.ROOT));
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setRol(rol);
        return toResponse(usuarios.save(usuario));
    }

    public AuthMeResponse actual(UsuarioPrincipal principal) {
        Usuario usuario = usuarios.findById(principal.id())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        if (!usuario.isActivo()) {
            throw new org.springframework.security.authentication.BadCredentialsException("Usuario inactivo");
        }
        return new AuthMeResponse(usuario.getId(), usuario.getNombre(), usuario.getCorreo(),
                usuario.getRol().getNombre());
    }

    public java.util.List<MecanicoResponse> mecanicos() {
        return usuarios.findByActivoTrueAndRol_NombreIgnoreCaseOrderByNombreAsc("Mecánico")
                .stream().map(u -> new MecanicoResponse(u.getId(), u.getNombre())).toList();
    }

    private UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(),
                u.getRol().getId(), u.getRol().getNombre());
    }
}
