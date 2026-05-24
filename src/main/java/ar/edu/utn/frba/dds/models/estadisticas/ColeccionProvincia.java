package ar.edu.utn.frba.dds.models.estadisticas;

import com.opencsv.bean.CsvBindByName;

import javax.persistence.*;

@Entity
@DiscriminatorValue("COLECCION_PROVINCIA")
public class ColeccionProvincia extends Estadistica {

  @CsvBindByName(column = "coleccion_id")
  @Column(name = "coleccion_id")
  private Integer coleccionId;

  @CsvBindByName(column = "coleccion_nombre")
  @Column(name = "coleccion_nombre")
  private String coleccionNombre;

  @CsvBindByName(column = "provincia")
  @Column(name = "provincia")
  private String provincia;

  @CsvBindByName(column = "cantidad")
  @Column(name = "cantidad")
  private Integer cantidad;

  public ColeccionProvincia() {
    super();
  }

  public ColeccionProvincia(int coleccionId, String coleccionNombre, String provincia, Integer cantidad) {
    super();
    this.coleccionId = coleccionId;
    this.coleccionNombre = coleccionNombre;
    this.provincia = provincia;
    this.cantidad = cantidad;
  }

  @Override
  public String[] toCsvRow() {
    return new String[]{String.valueOf(coleccionId), coleccionNombre, provincia, String.valueOf(cantidad)};
  }

  @Override
  public String[] getCsvHeaders() {
    return new String[]{"coleccion_id", "coleccion_nombre", "provincia", "cantidad"};
  }

  // Getters y Setters
  public Integer getColeccionId() {
    return coleccionId;
  }

  public void setColeccionId(Integer coleccionId) {
    this.coleccionId = coleccionId;
  }

  public String getColeccionNombre() {
    return coleccionNombre;
  }

  public void setColeccionNombre(String coleccionNombre) {
    this.coleccionNombre = coleccionNombre;
  }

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
}
