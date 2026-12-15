package pe.unsa.autotaller.security;

import java.security.Principal;
import pe.unsa.autotaller.model.Usuario;

public record UsuarioPrincipal(Long id, String nombre, String correo, String rol) implements Principal {
    public static UsuarioPrincipal from(Usuario usuario) {
        return new UsuarioPrincipal(usuario.getId(), usuario.getNombre(), usuario.getCorreo(),
                usuario.getRol().getNombre());
    }

    @Override
    public String getName() {
        return correo;
    }
}
