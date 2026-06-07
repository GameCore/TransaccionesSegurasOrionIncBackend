package orioninc.transaccion.segura.dto;

public class CancelarTransaccionDto{
private Long id;
private String referencia;
private String estatus;

// Getters y Setters
public Long getId() { return id; }
public void setId(Long id) { this.id = id; }
public String getReferencia() { return referencia; }
public void setReferencia(String referencia) { this.referencia = referencia; }
public String getEstatus() { return estatus; }
public void setEstatus(String estatus) { this.estatus = estatus; }
}
