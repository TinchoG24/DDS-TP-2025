package ar.edu.utn.frba.dds.models;

import javax.persistence.Embeddable;
import java.util.Objects;

/*JavaDoc.**/
@Embeddable
public class Coordenada {
  private double latitud;
  private double longitud;

  public Coordenada(Double latitud, Double longitud) {
    this.latitud = latitud;
    this.longitud = longitud;
  }

  public Coordenada() {
  }

  public void setLatitud(Double latitud) {
    this.latitud = latitud;
  }

  public Double getLatitud() {
    return latitud;
  }

  public void setLongitud(Double longitud) {
    this.longitud = longitud;
  }

  public Double getLongitud() {
    return longitud;
  }

  @Override
  public boolean equals(Object coord) {
    if (this == coord) {
      return true;
    }
    if (!(coord instanceof Coordenada)) {
      return false;
    }
    Coordenada that = (Coordenada) coord;
    return Math.abs(this.latitud - that.latitud) < 0.1
        && Math.abs(this.longitud - that.longitud) < 0.1;
  }

  @Override
  public int hashCode() {
    return Objects.hash(latitud, longitud);
  }
}
