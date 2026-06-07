package orioninc.transaccion.segura.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import orioninc.transaccion.segura.dto.LoginRequest;
import orioninc.transaccion.segura.entity.Usuario;
import orioninc.transaccion.segura.repository.UsuarioRepository;
import orioninc.transaccion.segura.security.JwtService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")// Ajusta esto según tus necesidades de CORS
public class LoginController {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    LoginController(JwtService jwtService,
                    UsuarioRepository usuarioRepository,
                    BCryptPasswordEncoder passwordEncoder) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    @Operation(
            summary = "Genera al cookie de sesion",
            description = "Genera la cookie de sesion una vez indentificado el usuario con sus respectivos accesos"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Autenticación institucional concedida"),
    })
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletResponse response) {

        Optional<Usuario> usuarioOpt = usuarioRepository.findByUsuario(loginRequest.username());

        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", 401, "error", "Usuario o contraseña incorrectos"));
        }

        Usuario usuarioDb = usuarioOpt.get();

        // Validar contraseña plana del Request vs Hash BCrypt de la BD
        if (!passwordEncoder.matches(loginRequest.password(), usuarioDb.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", 401, "error", "Usuario o contraseña incorrectos"));
        }

        // Asignación de Roles dinámica basada en el usuario de la BD (o estática de momento si lo requieres)
        List<String> roles;
        if ("admin".equalsIgnoreCase(usuarioDb.getUsuario())) {
            roles = List.of("ADMIN", "USER");
        } else {
            roles = List.of("USER");
        }

        // 2. GENERAR EL TOKEN CON TU MÉTODO ASIMÉTRICO RSA
        String tokenJwt = jwtService.generarTokenSimulado(loginRequest.username(), roles);

        // 3. ENCAPSULAR EL TOKEN EN UNA COOKIE HTTP-ONLY
        Cookie authCookie = new Cookie("authToken", tokenJwt);
        authCookie.setHttpOnly(true);       // Bloquea lectura desde JS en Angular, protegiendo contra XSS
        authCookie.setSecure(false);
        //authCookie.setDomain("orioninnovation.com"); //Dominion al cual tendra acceso en produccion
        authCookie.setPath("/");            // Disponible para todo el dominio de la API
        authCookie.setMaxAge(86400);        // Duración idéntica al token: 1 día (en segundos)

        // 4. INYECTAR LA COOKIE EN LA RESPUESTA
        response.addCookie(authCookie);

        // 5. RESPUESTA REGLAMENTARIA AL FRONTEND
        // No es necesario mandar el token en el JSON, ya va seguro en las cabeceras Set-Cookie
        return ResponseEntity.ok(Map.of(
                "status", 200,
                "message", "Autenticación institucional concedida",
                "username", loginRequest.username(),
                "roles", roles
        ));
    }
}
