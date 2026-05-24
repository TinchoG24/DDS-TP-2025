package ar.edu.utn.frba.dds.models.filtros;

import ar.edu.utn.frba.dds.exceptions.FiltroInvalidoException;
import ar.edu.utn.frba.dds.models.Hecho;

/** JavaDoc. */
public class FiltroTitulo implements Filtro {

  private final String titulo;

  public FiltroTitulo(String titulo) {
    if(titulo.isEmpty()) {
      throw new FiltroInvalidoException("Se intento crear un filtro invalido");
    }
    this.titulo = titulo;
  }

  @Override
  public Boolean filtrarSegunCondicion(Hecho hechoAfiltrar) {
    System.out.println("Filtro titulo" + titulo);
    System.out.println("Titulo Hecho" + hechoAfiltrar.getTitulo());
    System.out.println("Resultado condicion" + hechoAfiltrar.getTitulo().equals(titulo));
    return hechoAfiltrar.getTitulo().equals(titulo);
  }
}

//Tener en cuenta si es case senstive