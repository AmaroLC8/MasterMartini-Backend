package com.mastermartini.usuarios.config;

import com.mastermartini.usuarios.model.PlanProMotivo;
import com.mastermartini.usuarios.model.Rol;
import com.mastermartini.usuarios.model.Usuario;
import com.mastermartini.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

// Carga los usuarios iniciales en la base de datos si aún no existen registros.
// @Component: registra la clase en Spring para que la cree e inyecte sus dependencias.
// Al implementar CommandLineRunner, Spring ejecuta el método run() una vez, apenas arranca la aplicación.
@Component
public class DataSeeder implements CommandLineRunner {

    // Nombres de negocio por defecto para las 4 cuentas de prueba.
    private static final Map<String, String> NEGOCIOS_PRUEBA = Map.of(
            "cliente@example.com", "Panadería El Trigo",
            "instructor@example.com", "Atelier Rossi",
            "ventas@example.com", "Master Martini B2B",
            "admin@example.com", "Master Martini Chile"
    );

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // Spring entrega el repositorio y el codificador de contraseñas por el constructor.
    public DataSeeder(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Inserta los 4 usuarios de prueba si la tabla está vacía, completa sus nombres de negocio si faltan
    // migra el Plan Pro antiguo y marca la privacidad como aceptada. El cliente de prueba parte sin Plan Pro.
    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            String passwordEncriptada = passwordEncoder.encode("Demo1234");
            usuarioRepository.saveAll(List.of(
                    new Usuario("Carlos Mendoza", NEGOCIOS_PRUEBA.get("cliente@example.com"), "11111111-1",
                            "cliente@example.com", "912345678", "Panadería", "2 a 5 personas",
                            passwordEncriptada, Rol.CLIENTE, false),
                    new Usuario("Chef Marco Rossi", NEGOCIOS_PRUEBA.get("instructor@example.com"), "22222222-2",
                            "instructor@example.com", "923456789", "Chocolatería", "Master Martini",
                            passwordEncriptada, Rol.INSTRUCTOR, true),
                    new Usuario("Sofía Valdés", NEGOCIOS_PRUEBA.get("ventas@example.com"), "15482930-K",
                            "ventas@example.com", "934567890", "Comercial B2B", "Master Martini",
                            passwordEncriptada, Rol.VENTAS, true),
                    new Usuario("Admin Sistema", NEGOCIOS_PRUEBA.get("admin@example.com"), "18765432-7",
                            "admin@example.com", "945678901", "Administración", "Master Martini",
                            passwordEncriptada, Rol.ADMINISTRADOR, true)
            ));
        }
        completarNombresNegocioPrueba();
        migrarPlanProAntiguo();
        aceptarPrivacidadPrueba();
    }

    // Deja las 4 cuentas de prueba con la política de privacidad aceptada si aún no la tienen (idempotente).
    private void aceptarPrivacidadPrueba() {
        NEGOCIOS_PRUEBA.keySet().forEach(correo ->
                usuarioRepository.findByCorreo(correo)
                        .filter(u -> u.getPrivacidadAceptadaEn() == null)
                        .ifPresent(u -> {
                            u.aceptarPrivacidad();
                            usuarioRepository.save(u);
                        })
        );
    }

    // Pasa los Plan Pro antiguos (plan_pro = true sin fecha) a 1 mes desde hoy por COMPRAS (idempotente).
    private void migrarPlanProAntiguo() {
        List<Usuario> antiguos = usuarioRepository.findByPlanProAntiguoTrueAndPlanProHastaIsNull();
        antiguos.forEach(u -> {
            u.setPlanProHasta(Usuario.hoyEnChile().plusMonths(1));
            u.setPlanProMotivo(PlanProMotivo.COMPRAS);
            u.setPlanProActivadoPor("Sistema");
        });
        usuarioRepository.saveAll(antiguos);
    }

    // Completa nombreNegocio en las 4 cuentas de prueba si está vacío (idempotente para BD existente).
    private void completarNombresNegocioPrueba() {
        NEGOCIOS_PRUEBA.forEach((correo, negocio) ->
                usuarioRepository.findByCorreo(correo)
                        .filter(u -> u.getNombreNegocio() == null || u.getNombreNegocio().isBlank())
                        .ifPresent(u -> {
                            u.setNombreNegocio(negocio);
                            usuarioRepository.save(u);
                        })
        );
    }
}
