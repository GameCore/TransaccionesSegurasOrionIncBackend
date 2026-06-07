package orioninc.transaccion.segura.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class TransactionDTO {

    @NotNull(message = "La operacion es requerida")
    @Pattern(regexp = "^[a-zA-Z]+$", message = "La operacion solo debe contener caracteres")
    private String operacion;

    @NotNull(message = "El importe es requerido")
    @Pattern(regexp = "^\\d+(\\.\\d{1,2})?$", message = "El importe debe tener formato de moneda válido (ej. 100.00)")
    private String importe;

    @NotNull(message = "El cliente es requerido")
    @Pattern(regexp = "^[a-zA-Z\\s]{2,50}$", message = "El cliente debe ser texto de entre 2 y 50 caracteres")
    private String cliente;

    @NotNull(message = "El secreto es requerido")
    private String secreto;

    // Getters y Setters
    public String getOperacion() { return operacion; }
    public void setOperacion(String operacion) { this.operacion = operacion; }
    public String getImporte() { return importe; }
    public void setImporte(String importe) { this.importe = importe; }
    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
    public String getSecreto() { return secreto; }
    public void setSecreto(String secreto) { this.secreto = secreto; }
}