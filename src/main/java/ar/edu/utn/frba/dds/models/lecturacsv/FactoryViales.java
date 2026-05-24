package ar.edu.utn.frba.dds.models.lecturacsv;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.exceptions.CsvNormalizacionException;
import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvBindByNames;
import com.opencsv.bean.CsvDate;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import java.io.Reader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Iterator;


public class FactoryViales extends CsvFactory<FactoryViales> {

  @CsvBindByName(column = "latitud")
  private String latitud;

  @CsvBindByName(column = "longitud")
  private String longitud;

  @CsvDate("d/M/yyyy")
  @CsvBindByName(column = "fecha_hecho")
  public LocalDate fecha;

  @CsvDate("HH:mm:ss")
  @CsvBindByName(column="hora_hecho")
  public LocalTime hora;


  //---- descripcion
  @CsvBindByName(column = "provincia_nombre")
  private String provinciaNombre;

  @CsvBindByName(column = "tipo_lugar")
  private String tipoLugar;

  //---- titulo
  @CsvBindByName(column = "id_hecho")
  private Integer idHecho;

  @CsvBindByNames({
      @CsvBindByName(column = "modo_produccion_hecho"),
      @CsvBindByName(column = "categoria", profiles = "salida")
  })
  private String categoriaHecho;

  @CsvBindByName(column = "motivo_origen_registro")
  private String motivoOrigenRegistro;

  //----------------- Metodos -------------------


  public String getLatitud() {
    return latitud;
  }

  public String getLongitud() {
    return longitud;
  }

  public LocalDateTime getFecha() {
    return LocalDateTime.of(fecha, hora);
  }

  public String getCategoria() {
    return this.categoriaHecho;
  }

  public Integer getId() {
    return this.idHecho;
  }

  public String getMotivoOrigenRegistro() {
    return motivoOrigenRegistro;
  }

  public void setFecha(LocalDate fecha) {
    this.fecha = fecha;
  }

  public void setCategoria(String categoria) {
    this.categoriaHecho = categoria;
  }

  public void setMotivoOrigenRegistro(String motivoOrigenRegistro) {
    this.motivoOrigenRegistro = motivoOrigenRegistro;
  }

  public void verificarIntegridad() throws CsvNormalizacionException {
    //De esta manera estamos perdiendo robustez, al no saber q campo es el que falla. Checkearlo.

    if (this.getLatitud().compareTo("Perdido") == 0
        || this.getLatitud().compareTo("") == 0
        || this.getFecha() == null
        || this.getCategoria().compareTo("Sin determinar") == 0
        || this.getMotivoOrigenRegistro().compareTo("Sin determinar") == 0) {

      throw new CsvNormalizacionException("El hecho es invalido");
    }
  }

  public Hecho formatearHecho() {
    return new Hecho(
        this.motivoOrigenRegistro,
        this.provinciaNombre, this.tipoLugar, this.idHecho.toString() + "-" + this.categoriaHecho + "-" + this.motivoOrigenRegistro,
        this.getCategoria(),
        Double.parseDouble(this.getLatitud()),
        Double.parseDouble(this.getLongitud()),
        LocalDateTime.of(this.fecha, hora), null
    );
  }

  public Iterator<FactoryViales> crearLectura(Reader reader) {
    CsvToBean<FactoryViales> csvToBean = new CsvToBeanBuilder<FactoryViales>(reader)
        .withType(FactoryViales.class)
        .withSeparator(';')
        .withIgnoreLeadingWhiteSpace(true)
        .build();
    return csvToBean.iterator();
  }
}

