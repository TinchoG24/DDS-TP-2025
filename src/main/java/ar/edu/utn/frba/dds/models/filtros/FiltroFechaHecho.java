package ar.edu.utn.frba.dds.models.filtros;

import ar.edu.utn.frba.dds.exceptions.FiltroInvalidoException;
import ar.edu.utn.frba.dds.models.Hecho;

import java.time.LocalDateTime;


/** JavaDoc. */
public class FiltroFechaHecho implements Filtro {

  public LocalDateTime fechaOcurrenciaDesde;
  public LocalDateTime fechaOcurrenciaHasta;

  public FiltroFechaHecho(LocalDateTime fechaOcurrenciaDesde, LocalDateTime fechaOcurrenciaHasta) {
    if(fechaOcurrenciaDesde == null || fechaOcurrenciaHasta == null) {
      throw new FiltroInvalidoException("Se intento crear un filtro invalido");
    }

    this.fechaOcurrenciaDesde = fechaOcurrenciaDesde;
    this.fechaOcurrenciaHasta = fechaOcurrenciaHasta;
  }

  @Override
  public Boolean filtrarSegunCondicion(Hecho hechoFiltrar) {
    return hechoFiltrar.getFecha().isAfter(fechaOcurrenciaDesde)
    && hechoFiltrar.getFecha().isBefore(fechaOcurrenciaHasta);
    //return hechoFiltrar.getFecha().compareTo(this.fechaOcurrencia) == 0;
  }
}
