package ar.edu.utn.frba.dds.models.estadisticas;

import com.opencsv.bean.CsvBindByName;

import javax.persistence.*;

@Entity
@DiscriminatorValue("HORA_CATEGORIA")
public class HoraCategoria extends Estadistica {

  @CsvBindByName(column = "hora")
  @Column(name = "hora")
  private Integer hora;

  @CsvBindByName(column = "cantidad")
  @Column(name = "cantidad")
  private Integer cantidad;

  @Column(name = "categoria")
  private String categoria;

  public HoraCategoria() {
    super();
  }

  public HoraCategoria(Integer cantidad, Integer hora) {
    super();
    this.cantidad = cantidad;
    this.hora = hora;
  }

  public HoraCategoria(Integer cantidad, Integer hora, String categoria) {
    super();
    this.cantidad = cantidad;
    this.hora = hora;
    this.categoria = categoria;
  }

  @Override
  public String[] toCsvRow() {
    return new String[]{String.valueOf(hora), String.valueOf(cantidad), categoria != null ? categoria : ""};
  }

  @Override
  public String[] getCsvHeaders() {
    return new String[]{"hora", "cantidad", "categoria"};
  }

  // Getters y Setters
  public Integer getHora() {
    return hora;
  }

  public void setHora(Integer hora) {
    this.hora = hora;
  }

  public Integer getCantidad() {
    return cantidad;
  }

  public void setCantidad(Integer cantidad) {
    this.cantidad = cantidad;
  }

  public String getCategoria() {
    return categoria;
  }

  public void setCategoria(String categoria) {
    this.categoria = categoria;
  }
}
