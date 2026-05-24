package ar.edu.utn.frba.dds.models.estadisticas;

import com.opencsv.bean.CsvBindByName;

import javax.persistence.*;

@Entity
@DiscriminatorValue("HECHO_PROVINCIA")
public class HechoProvincia extends Estadistica {

  @CsvBindByName(column = "provincia")
  @Column(name = "provincia")
  private String provincia;

  @CsvBindByName(column = "cantidad")
  @Column(name = "cantidad")
  private Integer cantidad;

  @Column(name = "categoria")
  private String categoria; // opcional, para filtrar por categoría

  public HechoProvincia() {
    super();
  }

  public HechoProvincia(Integer cantidad, String provincia) {
    super();
    this.cantidad = cantidad;
    this.provincia = provincia;
  }

  public HechoProvincia(Integer cantidad, String provincia, String categoria) {
    super();
    this.cantidad = cantidad;
    this.provincia = provincia;
    this.categoria = categoria;
  }

  @Override
  public String[] toCsvRow() {
    return new String[]{provincia, String.valueOf(cantidad), categoria != null ? categoria : ""};
  }

  @Override
  public String[] getCsvHeaders() {
    return new String[]{"provincia", "cantidad", "categoria"};
  }

  // Getters y Setters
  public String getProvincia() {
    return provincia;
  }

  public void setProvincia(String provincia) {
    this.provincia = provincia;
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
