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

public class FactoryIncendios extends CsvFactory<FactoryIncendios> {

  @CsvBindByName(column = "lat")
  private String latitud;

  @CsvBindByName(column = "lng")
  private String longitud;

  @CsvDate("yyyy-MM-dd HH:mm:ss")
  @CsvBindByName(column = "fecha")
  public LocalDateTime fecha;

  // ---- Descripcion

  @CsvBindByName(column = "muertos")
  private String muertos;

  @CsvBindByName(column = "heridos")
  private String heridos;

  @CsvBindByName(column = "personal")
  private String personal;

  @CsvBindByName(column = "superficie")
  private String superficie;

  // --- Fin Descripcion

  @CsvBindByName(column = "id")
  private String tituloParcial;

  @CsvBindByName(column = "causa")
  private String categoriaHecho;

  //----------------- Metodos -------------------

  public String getLatitud() {
    return this.latitud;
  }

  public String getLongitud() {
    return this.longitud;
  }

  public LocalDateTime getFecha() {
    return this.fecha;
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

  public void verificarIntegridad() throws CsvNormalizacionException {

    if (this.getLatitud() == null || this.getLatitud().isEmpty()) {
      throw new CsvNormalizacionException("El hecho es invalido (latitud= " + this.getLatitud() + ")");
    }
    if (this.getFecha() == null) {
      throw new CsvNormalizacionException("El hecho es invalido (fecha= " + this.getFecha() + ")");
    }
    if (this.getCategoria() == null || this.getCategoria().isEmpty()) {
      throw new CsvNormalizacionException("El hecho es invalido (categoria= " + this.getCategoria() + ")");
    }
  }

  public Hecho formatearHecho() {
    return new Hecho(
        "Incendio - " + this.tituloParcial,
        "NO TIENE PROVINCIA", null, "Personal empleado: " + this.personal
        + ", heridos: " + this.heridos + ", muertos: " + this.muertos,
        this.getCategoria(),
        Double.parseDouble(this.getLatitud()),
        Double.parseDouble(this.getLongitud()),
        this.fecha, null
    );
  }

  public Iterator<FactoryIncendios> crearLectura(Reader reader) {
    CsvToBean<FactoryIncendios> csvToBean = new CsvToBeanBuilder<FactoryIncendios>(reader)
        .withType(FactoryIncendios.class)
        .withSeparator(',')
        .withIgnoreLeadingWhiteSpace(true)
        .build();
    return csvToBean.iterator();
  }
}
