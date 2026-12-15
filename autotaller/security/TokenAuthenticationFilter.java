package pe.unsa.autotaller.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import pe.unsa.autotaller.dao.AuthTokenRepository;
import pe.unsa.autotaller.model.AuthToken;

public class TokenAuthenticationFilter extends OncePerRequestFilter {

    private final AuthTokenRepository tokens;

    public TokenAuthenticationFilter(AuthTokenRepository tokens) {
        this.tokens = tokens;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String value = header.substring(7).trim();
            AuthToken token = value.isEmpty() ? null
                    : tokens.findByTokenAndExpiraEnAfter(value, Instant.now()).orElse(null);
            if (token != null && token.getUsuario().isActivo()) {
                UsuarioPrincipal principal = UsuarioPrincipal.from(token.getUsuario());
                var authentication = new UsernamePasswordAuthenticationToken(
                        principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + principal.rol())));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        chain.doFilter(request, response);
    }
}
