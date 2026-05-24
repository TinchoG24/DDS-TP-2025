package ar.edu.utn.frba.dds.repositorios;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDeDatos;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;
import java.util.List;

public class RepositorioFuentes implements WithSimplePersistenceUnit {

  public List<FuenteDeDatos> obtenerTodos() {
    return entityManager().createQuery("from FuenteDeDatos", FuenteDeDatos.class).getResultList();
  }

  public void guardar(FuenteDeDatos fuente) {
    entityManager().persist(fuente);
  }

  public FuenteDeDatos buscarPorId(int idParam) {
    return entityManager().createQuery("from FuenteDeDatos where id = :id_param",
            FuenteDeDatos.class)
        .setParameter("id_param", idParam)
        .getSingleResult();
  }

  public void eliminar(FuenteDeDatos fuente) {

    for (Hecho hecho : fuente.obtenerHechos()) {
      RepositorioHechos repo = new RepositorioHechos();
      repo.eliminar(hecho);
    }

    entityManager().remove(fuente);
  }

  public List<FuenteDeDatos> obtenerDeTipo(Class tipo) {
    return entityManager().createQuery("from FuenteDeDatos f where type(f) = :tipo",
            FuenteDeDatos.class)
        .setParameter("tipo", tipo)
        .getResultList();
  }

  public String obtenerTipoPorId(Integer id) {
    Class<?> tipo = entityManager().createQuery(
            "select type(f) from FuenteDeDatos f where f.id = :id",
            Class.class
        )
        .setParameter("id", id)
        .getSingleResult();

    return tipo.getSimpleName();
  }
  public <T extends FuenteDeDatos> T obtenerFuentePorTipoYId(Class<T> tipo, Integer id) {
    return entityManager().createQuery(
            "select f from " + tipo.getSimpleName() + " f where f.id = :id",
            tipo
        )
        .setParameter("id", id)
        .getSingleResult();
  }



  public void update(FuenteDeDatos fuente) {
    entityManager().merge(fuente);
  }
}
