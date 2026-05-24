package ar.edu.utn.frba.dds.models.estadisticas;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "estadistica")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_estadistica", discriminatorType = DiscriminatorType.STRING)
public abstract class Estadistica {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "fecha_registro", nullable = false)
  private LocalDate fechaRegistro;

  public Estadistica() {
    this.fechaRegistro = LocalDate.now();
  }

  // Método abstracto para exportar a CSV
  public abstract String[] toCsvRow();

  // Método abstracto para obtener los headers CSV
  public abstract String[] getCsvHeaders();

  // Getters y Setters
  public Long getId() {
    return id;
  }

  public LocalDate getFechaRegistro() {
    return fechaRegistro;
  }

  public void setFechaRegistro(LocalDate fechaRegistro) {
    this.fechaRegistro = fechaRegistro;
  }
}

