package pe.unsa.autotaller.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.unsa.autotaller.dto.AuthResponse;
import pe.unsa.autotaller.dto.AuthMeResponse;
import pe.unsa.autotaller.dto.MecanicoResponse;
import pe.unsa.autotaller.dto.LoginRequest;
import pe.unsa.autotaller.dto.UsuarioCreateRequest;
import pe.unsa.autotaller.dto.UsuarioResponse;
import pe.unsa.autotaller.security.UsuarioPrincipal;
import pe.unsa.autotaller.service.AuthService;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/auth/me")
    public AuthMeResponse actual(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return authService.actual(principal);
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE_Administrador')")
    public UsuarioResponse crear(@Valid @RequestBody UsuarioCreateRequest request) {
        return authService.crear(request);
    }

    @GetMapping("/usuarios/mecanicos")
    public java.util.List<MecanicoResponse> mecanicos() {
        return authService.mecanicos();
    }
}
