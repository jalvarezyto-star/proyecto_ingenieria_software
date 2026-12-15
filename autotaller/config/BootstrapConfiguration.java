package pe.unsa.autotaller.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import pe.unsa.autotaller.dao.RolRepository;
import pe.unsa.autotaller.dao.UsuarioRepository;
import pe.unsa.autotaller.model.Rol;
import pe.unsa.autotaller.model.Usuario;

@Configuration
public class BootstrapConfiguration {

    @Bean
    ApplicationRunner bootstrapRoles(RolRepository roles, UsuarioRepository usuarios, PasswordEncoder encoder) {
        return args -> {
            for (String nombre : new String[] {"Administrador", "Recepcionista", "Mecánico"}) {
                roles.findByNombreIgnoreCase(nombre).orElseGet(() -> {
                    Rol rol = new Rol();
                    rol.setNombre(nombre);
                    return roles.save(rol);
                });
            }
            String correo = System.getenv("AUTOTALLER_ADMIN_EMAIL");
            String password = System.getenv("AUTOTALLER_ADMIN_PASSWORD");
            if (correo != null && !correo.isBlank() && password != null && !password.isBlank()
                    && !usuarios.existsByCorreoIgnoreCase(correo.trim())) {
                Rol adminRole = roles.findByNombreIgnoreCase("Administrador").orElseThrow();
                Usuario admin = new Usuario();
                admin.setNombre(System.getenv().getOrDefault("AUTOTALLER_ADMIN_NAME", "Administrador"));
                admin.setCorreo(correo.trim().toLowerCase(java.util.Locale.ROOT));
                admin.setPasswordHash(encoder.encode(password));
                admin.setRol(adminRole);
                usuarios.save(admin);
            }
        };
    }
}
