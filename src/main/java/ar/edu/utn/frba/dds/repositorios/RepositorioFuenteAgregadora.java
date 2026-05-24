package ar.edu.utn.frba.dds.repositorios;

import ar.edu.utn.frba.dds.models.Hecho;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;
import java.util.List;

public class RepositorioFuenteAgregadora implements WithSimplePersistenceUnit {

  public void guardar(Hecho hecho) {
    entityManager().persist(hecho);
  }

  public List<Hecho> obtenerTodos() {
    return entityManager().createQuery("from Hecho", Hecho.class).getResultList();
  }

  public Hecho buscar(Hecho hecho) {
    return entityManager().find(Hecho.class, hecho);
  }
}