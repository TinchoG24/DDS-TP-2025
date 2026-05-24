package ar.edu.utn.frba.dds.models.filtros;

import ar.edu.utn.frba.dds.models.Hecho;

/** JavaDoc. */
public interface Filtro {

  Boolean filtrarSegunCondicion(Hecho hechoFiltrar);

}
