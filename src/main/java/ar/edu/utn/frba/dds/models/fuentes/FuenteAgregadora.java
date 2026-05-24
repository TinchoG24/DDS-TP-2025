package ar.edu.utn.frba.dds.models.fuentes;

import ar.edu.utn.frba.dds.models.Hecho;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.ManyToMany;

@Entity
@DiscriminatorValue("AGREGADORA")
public class FuenteAgregadora extends FuenteDeDatos {

  @ManyToMany
  private final List<FuenteDeDatos> fuentesDeDatos = new ArrayList<>();

  public FuenteAgregadora(List<FuenteDeDatos> fuentesDeDatos, String titulo) {
    this.fuentesDeDatos.addAll(fuentesDeDatos);
    hechosLocales = obtenerTodosLosHechos();
    this.titulo = titulo;
  }

  public FuenteAgregadora() {
  }

  public List<Hecho> obtenerTodosLosHechos() {
    final List<Hecho> hechos = new ArrayList<>();
    fuentesDeDatos.forEach(fuente -> {
      hechos.addAll(fuente.obtenerHechos());
    });
    return hechos;
  }

  @Override
  public void actualizar() {
    List<Hecho> hechosNuevos = obtenerTodosLosHechos();

    for (Hecho hecho : hechosNuevos) {
      if (!hechosLocales.contains(hecho)) {
        hechosLocales.add(hecho);
      }
    }
  }
}
