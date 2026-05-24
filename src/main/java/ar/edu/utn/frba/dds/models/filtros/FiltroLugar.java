package ar.edu.utn.frba.dds.models.filtros;

import ar.edu.utn.frba.dds.exceptions.FiltroInvalidoException;
import ar.edu.utn.frba.dds.models.Hecho;

/**
 * JavaDoc.
 */
public class FiltroLugar implements Filtro {

  private double latitud;
  private double longitud;

  public FiltroLugar(double latitud, double longitud) {


    this.latitud = latitud;
    this.longitud = longitud;
  }

  @Override
  public Boolean filtrarSegunCondicion(Hecho hechoFiltrar) {
    if (hechoFiltrar.getLatitud() == null || hechoFiltrar.getLongitud() == null) {
      return false;
    }

    System.out.println("Lat del hecho: " + hechoFiltrar.getLatitud() + ", Lat de filtro: " + latitud);
    System.out.println("\n Latitud cerca: " + estaCerca(hechoFiltrar.getLatitud(), latitud));
    System.out.println("Longitud cerca: " + estaCerca(hechoFiltrar.getLongitud(), longitud));

    return estaCerca(hechoFiltrar.getLatitud(), latitud)
        && estaCerca(hechoFiltrar.getLongitud(), longitud);
  }

  private boolean estaCerca(double value, double expected) {
    double margen = 0.00001;

    return value >= (expected - margen) &&
      value <= (expected + margen);
  }
}
