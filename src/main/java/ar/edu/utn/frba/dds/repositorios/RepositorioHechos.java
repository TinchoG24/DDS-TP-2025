package ar.edu.utn.frba.dds.repositorios;

import ar.edu.utn.frba.dds.models.Coleccion;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDinamica;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;
import java.util.List;
import org.hibernate.search.jpa.FullTextEntityManager;
import org.hibernate.search.jpa.Search;
import org.hibernate.search.query.dsl.QueryBuilder;

public class RepositorioHechos implements WithSimplePersistenceUnit {

  public void guardar(Hecho hecho) {
    entityManager().persist(hecho);
  }

  public void update(Hecho hecho) {
    entityManager().merge(hecho);
  }

  public void actualizar(Hecho hecho) {
    entityManager().merge(hecho);
  }

  public List<Hecho> obtenerTodos() {
    return entityManager().createQuery("from Hecho h where h.estado != ar.edu.utn.frba.dds.models.EstadoHecho.ELIMINADO", Hecho.class).getResultList();
  }

  public Hecho buscarPorid(int id) {
    return entityManager().createQuery("from Hecho where id = :id", Hecho.class)
        .setParameter("id", id).getSingleResult();
  }

  public void guardarMuchos(List<Hecho> hechos) {
    hechos.forEach(this::guardar);
  }

  public List<Hecho> buscarPorFullText(String fulltext) {
    FullTextEntityManager fullTextEntityManager = Search.getFullTextEntityManager(entityManager());

    try {
      // Crear índices si no existen
      fullTextEntityManager.createIndexer().startAndWait();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }

    // Construir el QueryBuilder
    QueryBuilder qb = fullTextEntityManager.getSearchFactory()
        .buildQueryBuilder().forEntity(Hecho.class).get();

    // Construir la query Lucene
    org.apache.lucene.search.Query luceneQuery = qb
        .keyword()
        .onFields("titulo", "descripcion")
        .matching(fulltext)
        .createQuery();

    // Convertirla en query JPA
    javax.persistence.Query jpaQuery =
        fullTextEntityManager.createFullTextQuery(luceneQuery, Hecho.class);

    // Ejecutar y devolver resultados filtrando eliminados
    List<Hecho> resultados = jpaQuery.getResultList();
    return resultados.stream()
        .filter(h -> h.getEstado() != ar.edu.utn.frba.dds.models.EstadoHecho.ELIMINADO)
        .toList();
  }

  public List<Hecho> buscarFulltextEnColeccion(String fulltext, Coleccion coleccion) {
    FullTextEntityManager fullTextEntityManager = Search.getFullTextEntityManager(entityManager());

    try {
      fullTextEntityManager.createIndexer().startAndWait();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }

    QueryBuilder qb = fullTextEntityManager.getSearchFactory()
        .buildQueryBuilder().forEntity(Hecho.class).get();

    org.apache.lucene.search.Query luceneQuery = qb
        .keyword()
        .onFields("titulo", "descripcion")
        .matching(fulltext)
        .createQuery();

    javax.persistence.Query jpaQuery =
        fullTextEntityManager.createFullTextQuery(luceneQuery, Hecho.class);

    List<Hecho> resultados = jpaQuery.getResultList();

    // 🔸 Filtrás sólo los hechos que pertenecen a la colección y no están eliminados
    return resultados.stream()
        .filter(h -> coleccion.getFuente().obtenerHechos().contains(h))
        .filter(h -> h.getEstado() != ar.edu.utn.frba.dds.models.EstadoHecho.ELIMINADO)
        .toList();
  }


  public List<Hecho> buscarHechosUsuario(Long idUsuario) {
    return entityManager().createQuery(
            "SELECT h FROM Hecho h WHERE h.autor.id = :idUsuario AND h.estado != ar.edu.utn.frba.dds.models.EstadoHecho.ELIMINADO", Hecho.class)
        .setParameter("idUsuario", idUsuario)
        .getResultList();
  }

  public List<Hecho> buscarFulltextUsuario(Long idUsuario, String fulltext) {
    FullTextEntityManager fullTextEntityManager = Search.getFullTextEntityManager(entityManager());

    try {
      // Asegura que el índice esté creado
      fullTextEntityManager.createIndexer().startAndWait();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }

    // Construir query de Hibernate Search
    QueryBuilder qb = fullTextEntityManager.getSearchFactory()
        .buildQueryBuilder().forEntity(Hecho.class).get();

    org.apache.lucene.search.Query luceneQuery = qb
        .keyword()
        .onFields("titulo", "descripcion")
        .matching(fulltext)
        .createQuery();

    javax.persistence.Query jpaQuery =
        fullTextEntityManager.createFullTextQuery(luceneQuery, Hecho.class);

    List<Hecho> resultados = jpaQuery.getResultList();

    // 🔸 Ahora obtenemos todos los hechos de fuentes dinámicas (ya filtrados sin eliminados)
    List<Hecho> hechosUsuario = this.buscarHechosUsuario(idUsuario);

    // 🔸 Filtramos los resultados de fulltext para quedarnos con los hechos dinámicos
    return resultados.stream()
        .filter(hechosUsuario::contains)
        .toList();
  }

  public void eliminar(Hecho hecho) {
    entityManager().remove(hecho);
  }
}
