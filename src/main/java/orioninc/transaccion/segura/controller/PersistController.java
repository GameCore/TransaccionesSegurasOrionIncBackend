package orioninc.transaccion.segura.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import orioninc.transaccion.segura.dto.TransactionResponse;
import orioninc.transaccion.segura.entity.Transaccion;
import orioninc.transaccion.segura.repository.TransaccionRepository;

import java.util.Random;

@RestController
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")// Ajusta esto según tus necesidades de CORS
@RequestMapping("/api/v2/transactions")
public class PersistController {

    private final TransaccionRepository repository;
    private final Random random = new Random();

    public PersistController(TransaccionRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> guardarTransaccion(@RequestBody Transaccion transaccion) {
        // 1. Generar referencia numérica aleatoria de 6 dígitos
        int numReferencia = 100000 + random.nextInt(900000);
        transaccion.setReferencia(String.valueOf(numReferencia));
        transaccion.setEstatus("Aprobada");
        Transaccion guardada = repository.save(transaccion);

        // 4. Construir respuesta requerida
        TransactionResponse response = new TransactionResponse(
                String.valueOf(guardada.getId()),
                guardada.getEstatus(),
                guardada.getReferencia(),
                guardada.getOperacion()
        );

        return ResponseEntity.ok(response);
    }
}