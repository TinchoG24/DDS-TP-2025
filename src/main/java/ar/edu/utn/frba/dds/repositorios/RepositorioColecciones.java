package ar.edu.utn.frba.dds.repositorios;

import ar.edu.utn.frba.dds.exceptions.ColeccionNoEncontradaException;
import ar.edu.utn.frba.dds.models.Coleccion;
import ar.edu.utn.frba.dds.models.Hecho;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;

import javax.persistence.NoResultException;
import java.util.List;

public class RepositorioColecciones implements WithSimplePersistenceUnit {

  public void guardar(Coleccion coleccion) {
    entityManager().persist(coleccion);
  }

  public List<Coleccion> obtenerTodos() {
    return entityManager().createQuery("from Coleccion", Coleccion.class).getResultList();
  }

  public Coleccion actualizar(Coleccion coleccion) {
    return entityManager().merge(coleccion);
  }

  public Coleccion buscarPorId(int idBuscado) {
    Coleccion colec;
    try{
       colec = entityManager().createQuery("from Coleccion where id = :id_buscado", Coleccion.class)
          .setParameter("id_buscado", idBuscado)
          .getSingleResult();
    } catch (NoResultException e) {
      throw new ColeccionNoEncontradaException(e.getMessage());
    }

    return colec;
  }

  public void update(Coleccion coleccion) {
    entityManager().merge(coleccion);
  }

  public void eliminar(Coleccion coleccion) {
    entityManager().remove(coleccion);
  }
}
