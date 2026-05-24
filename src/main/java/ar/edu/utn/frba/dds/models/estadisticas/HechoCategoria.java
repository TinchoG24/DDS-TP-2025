package ar.edu.utn.frba.dds.models.estadisticas;

import com.opencsv.bean.CsvBindByName;

import javax.persistence.*;

@Entity
@DiscriminatorValue("HECHO_CATEGORIA")
public class HechoCategoria extends Estadistica {

  @CsvBindByName(column = "categoria")
  @Column(name = "categoria")
  private String categoria;

  @CsvBindByName(column = "cantidad")
  @Column(name = "cantidad")
  private Integer cantidad;

  public HechoCategoria() {
    super();
  }

  public HechoCategoria(Integer cantidad, String categoria) {
    super();
    this.cantidad = cantidad;
    this.categoria = categoria;
  }

  @Override
  public String[] toCsvRow() {
    return new String[]{categoria, String.valueOf(cantidad)};
  }

  @Override
  public String[] getCsvHeaders() {
    return new String[]{"categoria", "cantidad"};
  }

  // Getters y Setters
  public String getCategoria() {
    return categoria;
  }

  public void setCategoria(String categoria) {
    this.categoria = categoria;
  }

  public Integer getCantidad() {
    return cantidad;
  }

  public void setCantidad(Integer cantidad) {
    this.cantidad = cantidad;
  }
}
