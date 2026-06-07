package orioninc.transaccion.segura.controller;

import jakarta.servlet.http.Cookie;
import jakarta.validation.Valid;
import org.aspectj.apache.bcel.classfile.Code;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import orioninc.transaccion.segura.dto.CancelarTransaccionDto;
import orioninc.transaccion.segura.dto.TransactionDTO;
import orioninc.transaccion.segura.repository.TransaccionRepository;
import orioninc.transaccion.segura.service.CryptoService;

@RestController
@RequestMapping("/api/v1")
public class TransactionController {

    private final CryptoService cryptoService;
    private final RestTemplate restTemplate;
    private final TransaccionRepository transaccionRepository;

    @Value("${api2.url:http://localhost:8082/api/v2/transactions}")
    private String api2Url;

    @Value("${AES_SECRET_KEY}")
    private String aesSecretKey;

    public TransactionController(CryptoService cryptoService, TransaccionRepository transaccionRepository) {
        this.cryptoService = cryptoService;
        this.restTemplate = new RestTemplate();
        this.transaccionRepository = transaccionRepository;
    }


    @GetMapping("/key")
    public ResponseEntity<String> getKey(){
        return ResponseEntity.status(HttpStatus.OK).body(aesSecretKey);
    }

    @PostMapping("/procesar")
    public ResponseEntity<?> procesarTransaccion(@Valid @RequestBody TransactionDTO request) {
        try {
            // 1. Descifrar el secreto recibido del front
            String secretoDescifrado = cryptoService.decrypt(request.getSecreto());
            request.setSecreto(secretoDescifrado);

            // 2. Consumir la Segunda API usando RestTemplate
            ResponseEntity<Object> response = restTemplate.postForEntity(api2Url, request, Object.class);

            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error procesando el descifrado o comunicación: " + e.getMessage());
        }
    }

    @PatchMapping("/cancelar")
    public ResponseEntity<?> cancelarTransaccion(@RequestBody CancelarTransaccionDto dto) {

        // Validar que el valor solicitado sea estrictamente "cancelar"
        if (dto.getEstatus() == null || !dto.getEstatus().equalsIgnoreCase("cancelar")) {
            return ResponseEntity.badRequest().body("El estatus enviado debe ser 'cancelar'");
        }

        int filasActualizadas = transaccionRepository.cancelarTransaccion(dto.getId(), dto.getReferencia(), "Cancelada");

        if (filasActualizadas > 0) {
            return ResponseEntity.ok().body("Transacción cancelada exitosamente.");
        } else {
            return ResponseEntity.status(404)
                    .body("No se pudo cancelar. Verifique el ID, la referencia o si la transacción ya no está 'Aprobada'.");
        }
    }
}
