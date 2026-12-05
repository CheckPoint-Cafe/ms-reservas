package cl.checkpoint.reservas.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "reserva", indexes = @Index(name = "idx_reserva_fecha_horario", columnList = "fecha, horario"))
public class Reserva {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotNull(message = "El clienteId es obligatorio")
  @Positive(message = "El clienteId debe ser positivo")
  @Column(nullable = false)
  private Long clienteId;

  @NotBlank(message = "El espacio es obligatorio")
  @Size(max = 60, message = "El espacio admite hasta 60 caracteres")
  @Column(nullable = false, length = 60)
  private String espacio;

  @NotBlank(message = "La fecha es obligatoria")
  @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$", message = "La fecha debe tener formato yyyy-MM-dd")
  @Column(nullable = false, length = 10)
  private String fecha;

  @NotBlank(message = "El horario es obligatorio")
  @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "El horario debe tener formato HH:mm")
  @Column(nullable = false, length = 5)
  private String horario;

  /** Lo asigna el sistema (ACTIVA / CANCELADA): el cliente no lo puede fijar. */
  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  @Column(length = 20)
  private String estado;

  public Long getId() {
    return id;
  }

  public Long getClienteId() {
    return clienteId;
  }

  public void setClienteId(Long value) {
    this.clienteId = value;
  }

  public String getEspacio() {
    return espacio;
  }

  public void setEspacio(String value) {
    this.espacio = value;
  }

  public String getFecha() {
    return fecha;
  }

  public void setFecha(String value) {
    this.fecha = value;
  }

  public String getHorario() {
    return horario;
  }

  public void setHorario(String value) {
    this.horario = value;
  }

  public String getEstado() {
    return estado;
  }

  public void setEstado(String value) {
    this.estado = value;
  }
}
