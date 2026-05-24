package ar.edu.utn.frba.dds.models.estadisticas;

import com.opencsv.bean.CsvBindByName;

import javax.persistence.*;

@Entity
@DiscriminatorValue("SOLICITUD_SPAM")
public class SolicitudSpamCantidad extends Estadistica {

  @CsvBindByName(column = "cantidad")
  @Column(name = "cantidad")
  private Integer cantidad;

  public SolicitudSpamCantidad() {
    super();
  }

  public SolicitudSpamCantidad(Integer cantidad) {
    super();
    this.cantidad = cantidad;
  }

  @Override
  public String[] toCsvRow() {
    return new String[]{String.valueOf(cantidad)};
  }

  @Override
  public String[] getCsvHeaders() {
    return new String[]{"cantidad"};
  }

  // Getters y Setters
  public Integer getCantidad() {
    return cantidad;
  }

  public void setCantidad(Integer cantidad) {
    this.cantidad = cantidad;
  }
}
