package ar.edu.utn.frba.dds.models;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;
import com.opencsv.bean.CsvIgnore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.persistence.*;

import org.hibernate.search.annotations.Field;
import org.hibernate.search.annotations.Indexed;

/**
 * JavaDoc.
 */
@Entity
@Indexed
public class Hecho {

  @Id
  @GeneratedValue
  private int id;

  @CsvBindByName(column = "TITULO")
  @Field
  public String titulo;

  @CsvBindByName(column = "DESCRIPCION")
  @Field
  public String descripcion;

  @CsvBindByName(column = "PROVINCIA")
  @Field
  public String provincia;

  @CsvBindByName(column = "TIPO_LUGAR")
  @Field
  public String tipoLugar;

  @CsvBindByName(column = "CATEGORIA")
  public String categoria;

  @CsvBindByName(column = "LATITUD")
  @Deprecated
  @Transient
  public Double latitud;

  @CsvBindByName(column = "LONGITUD")
  @Deprecated
  @Transient
  public Double longitud;

  @Embedded
  Coordenada coordenada = new Coordenada();

  @CsvDate("dd/MM/yyyy HH:mm:ss")
  @CsvBindByName(column = "FECHA_OCURRENCIA")
  @Column(columnDefinition = "DATETIME")
  public LocalDateTime fecha;

  @CsvDate("dd/MM/yyyy HH:mm:ss")
  @CsvBindByName(column = "FECHA_CARGA")
  @Column(columnDefinition = "DATETIME")
  public LocalDateTime fechaDeCarga;

  @CsvBindByName(column = "ORIGEN_HECHO")
  @Enumerated(EnumType.STRING)
  public OrigenHecho origen = OrigenHecho.DESCONOCIDO;

//  @CsvIgnore
//  public String autor;

  @CsvIgnore
  @Enumerated(EnumType.STRING)
  private EstadoHecho estado = EstadoHecho.PENDIENTE;

  @ManyToOne(optional = true)
  @JoinColumn(name = "usuario_id", nullable = true)
  public Usuario autor;

  @ElementCollection
  List<String> urlImagenes = new ArrayList<>();

  @ElementCollection
  List<String> urlVideos = new ArrayList<>();

  public Hecho() {
  }

  public Hecho(String titulo, String provincia, String tipoLugar, String descripcion,
               String categoria, Double latitud, Double longitud, LocalDateTime fecha, LocalDateTime fechaDeCarga) {
    this.titulo = titulo;
    this.descripcion = descripcion;
    this.provincia = provincia;
    this.tipoLugar = tipoLugar;
    this.categoria = categoria;
    this.coordenada = new Coordenada(latitud, longitud);
    this.fecha = fecha;

    this.fechaDeCarga = Objects.requireNonNullElseGet(fechaDeCarga, LocalDateTime::now);
  }

  public String getTitulo() {
    return this.titulo;
  }

  public String getCategoria() {
    return this.categoria;
  }

  public Double getLatitud() {
    return this.coordenada.getLatitud();
  }

  public Double getLongitud() {
    return this.coordenada.getLongitud();
  }

  public void setCoordenada(Coordenada coordenada) {
    this.coordenada = coordenada;
  }

  public LocalDateTime getFecha() {
    return this.fecha;
  }

  public String getProvincia() {
    return this.provincia;
  }

  public String getTipoLugar() {
    return this.tipoLugar;
  }

  public String getDescripcion() {
    return this.descripcion;
  }

  public LocalDateTime getFechaDeCarga() {
    return this.fechaDeCarga;
  }

  public OrigenHecho getOrigen() {
    return origen;
  }

  public Usuario getAutor() {
    return autor;
  }

  public EstadoHecho getEstado() {
    return estado;
  }

  public void setEstado(EstadoHecho estado) {
    this.estado = estado;
  }

  public void setAutor(Usuario autor) {
    this.autor = autor;
  }

  public void setTitulo(String titulo) {
    this.titulo = titulo;
  }

  public void setCategoria(String categoria) {
    this.categoria = categoria;
  }

  public void setLatitud(Double latitud) {
    this.coordenada.setLatitud(latitud);
  }

  public void setLongitud(Double longitud) {
    this.coordenada.setLongitud(longitud);
  }

  public void setFecha(LocalDateTime fecha) {
    this.fecha = fecha;
  }

  public void setProvincia(String provincia) {
    this.provincia = provincia;
  }

  public void setDescripcion(String descripcion) {
    this.descripcion = descripcion;
  }

  public void setTipoLugar(String tipoLugar) {
    this.tipoLugar = tipoLugar;
  }

  public Coordenada getCoordenada() {
    return coordenada;
  }

  public void setOrigen(OrigenHecho origen) {
    this.origen = origen;
  }

  public void setFechaDeCarga(LocalDateTime fechaDeCarga) {
    this.fechaDeCarga = fechaDeCarga;
  }

  public void setId(int id) {
    this.id = id;
  }

  public int getId() {
    return this.id;
  }

  public void agregarImagen(String url) {
    this.urlImagenes.add(url);
  }

  public List<String> getUrlImagenes() {
    return urlImagenes;
  }

  public void agregarVideo(String url) {
    this.urlVideos.add(url);
  }

  public List<String> getUrlVideos() {
    return urlVideos;
  }

  public boolean puedeEditar(Usuario usuario) {

    return (this.origen.puedeEditar()
        && this.autor.equals(usuario)
        && !this.fechaDeCarga.plusDays(7).isBefore(LocalDateTime.now()));
  }

  public boolean comparar(Hecho hecho) {
    return this.titulo.equals(hecho.getTitulo()) && this.categoria.equals(hecho.categoria);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Hecho)) return false;
    Hecho that = (Hecho) o;
    return Objects.equals(this.id, that.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }

  // Método helper para los templates
  public boolean isEliminado() {
    return this.estado == EstadoHecho.ELIMINADO;
  }
}
