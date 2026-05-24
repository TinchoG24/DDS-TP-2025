package ar.edu.utn.frba.dds.models.lecturacsv;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.exceptions.CsvNormalizacionException;
import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import java.io.Reader;
import java.time.LocalDateTime;
import java.util.Iterator;

public class FactoryDesastresNaturales extends CsvFactory<FactoryDesastresNaturales> {

  @CsvBindByName(column = "Latitude")
  private String latitud;

  @CsvBindByName(column = "Longitude")
  private String longitud;

  @CsvDate("yyyy-MM-dd HH:mm:ss")
  @CsvBindByName(column = "Entry Date")
  public LocalDateTime fecha;

  // ---- Descripcion

  @CsvBindByName(column = "Region")
  private String region;

  @CsvBindByName(column = "Subregion")
  private String subregion;

  @CsvBindByName(column = "Country")
  private String country;

  // --- Fin Descripcion
  // --- Titulo

  @CsvBindByName(column = "Disaster Group")
  private String grupoDesastre;

  @CsvBindByName(column = "Disaster Subgroup")
  private String subgrupoDesastre;

  // ---- Fin titulo

  @CsvBindByName(column = "Disaster Type")
  private String categoriaHecho;

  //----------------- Metodos -------------------

  public String getLatitud() {
    return latitud;
  }

  public String getLongitud() {
    return longitud;
  }

  public LocalDateTime getFecha() {
    return fecha;
  }

  public String getCategoria() {
    return this.categoriaHecho;
  }

  public void setFecha(LocalDateTime fecha) {
    this.fecha = fecha;
  }

  public void setCategoria(String categoria) {
    this.categoriaHecho = categoria;
  }

  public String convertDecimal(String decimal) {
    return decimal.replace(",", ".");
  }

  public void verificarIntegridad() throws CsvNormalizacionException {
    //De esta manera estamos perdiendo robustez, al no saber q campo es el que falla. Checkearlo.

    if (this.getLatitud() == null
        || this.getLatitud().compareTo("") == 0
        || this.getFecha() == null
        || this.getCategoria().isEmpty()) {
      throw new CsvNormalizacionException("El hecho es invalido");
    }
  }

  public Hecho formatearHecho() {
    return new Hecho(
        "Desastre natural del tipo: " + this.grupoDesastre + " " + this.subgrupoDesastre,
        this.country, null,
        "Ocurrido en: " + this.region + " " + this.subregion,
        this.getCategoria(),
        Double.parseDouble(this.convertDecimal(this.getLatitud())),
        Double.parseDouble(this.convertDecimal(this.getLongitud())),
        this.fecha , null
    );
  }

  public Iterator<FactoryDesastresNaturales> crearLectura(Reader reader) {
    CsvToBean<FactoryDesastresNaturales> csvToBean =
        new CsvToBeanBuilder<FactoryDesastresNaturales>(reader)
        .withType(FactoryDesastresNaturales.class)
        .withSeparator(',')
        .withIgnoreLeadingWhiteSpace(true)
        .build();
    return csvToBean.iterator();
  }
}
