package ar.edu.utn.frba.dds.models;

import ar.edu.utn.frba.dds.repositorios.RepositorioSolicitudes;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

/** JavaDoc. */
@Entity
public class  SolicitudEliminacion {

  @Id
  @GeneratedValue()
  private int id;

  @Column
  public String motivo;

  @Enumerated(EnumType.STRING)
  public EstadoSolicitud estado;

  @ManyToOne
  @JoinColumn
  public Hecho hecho;

  @Column
  public boolean esSpam = false;

  public SolicitudEliminacion(Hecho hecho, String motivo) {
    this.hecho = hecho;
    this.motivo = motivo;
    this.estado = EstadoSolicitud.PENDIENTE;
  }

  public SolicitudEliminacion() {
  }

  public int getId() {
    return this.id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public Hecho getHecho() {
    return this.hecho;
  }

  public EstadoSolicitud getEstado() {
    return estado;
  }

  public String getMotivo() {
    return motivo;
  }

  public void rechazarSolicitud() {
    this.estado = EstadoSolicitud.RECHAZADA;
  }

  public void setEsSpam(boolean bool) {
    this.esSpam = bool;
  }

  public boolean getEsSpam() {
    return this.esSpam;
  }

  public boolean isEsSpam() {
    return this.esSpam;
  }

  public void aceptarSolicitud() {
    this.estado = EstadoSolicitud.APROBADA;
    // Marcar el hecho como eliminado
    this.hecho.setEstado(EstadoHecho.ELIMINADO);
  }

  // Métodos helper para los templates
  public boolean isPendiente() {
    return this.estado == EstadoSolicitud.PENDIENTE;
  }

  public boolean isAceptada() {
    return this.estado == EstadoSolicitud.APROBADA;
  }

  public boolean isRechazada() {
    return this.estado == EstadoSolicitud.RECHAZADA;
  }
}
