package ar.edu.utn.frba.dds.models.filtros;

import ar.edu.utn.frba.dds.exceptions.FiltroInvalidoException;
import ar.edu.utn.frba.dds.models.Hecho;
import java.time.LocalDateTime;


/** JavaDoc. */
public class FiltroFechaCarga implements Filtro {

  public LocalDateTime fechaAntes;
  public LocalDateTime fechaDespues;

  public FiltroFechaCarga(LocalDateTime fechaAntes, LocalDateTime fechaDespues) {
    if(fechaAntes == null || fechaDespues == null) {
      throw new FiltroInvalidoException("Se intento crear un filtro invalido");
    }

    this.fechaAntes = fechaAntes;
    this.fechaDespues = fechaDespues;
  }

  @Override
  public Boolean filtrarSegunCondicion(Hecho hechoAfiltrar) {
    return hechoAfiltrar.getFechaDeCarga().withNano(0).isAfter(fechaAntes.withNano(0))
        && hechoAfiltrar.getFechaDeCarga().withNano(0).isBefore(fechaDespues.withNano(0));
  }
  //Si devuelve TRUE es porque ese hecho tiene que estar en la coleccion
}
