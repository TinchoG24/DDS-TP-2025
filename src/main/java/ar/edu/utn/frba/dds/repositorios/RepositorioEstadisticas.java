package ar.edu.utn.frba.dds.repositorios;

import ar.edu.utn.frba.dds.models.estadisticas.*;
import ar.edu.utn.frba.dds.models.EstadoHecho;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.List;

public class RepositorioEstadisticas implements WithSimplePersistenceUnit {

  public void guardar(Estadistica estadistica) {
    entityManager().persist(estadistica);
  }

  public void guardarTodas(List<? extends Estadistica> estadisticas) {
    estadisticas.forEach(this::guardar);
  }

  public List<Estadistica> obtenerTodas() {
    return entityManager()
        .createQuery("SELECT e FROM Estadistica e", Estadistica.class)
        .getResultList();
  }

  public <T extends Estadistica> List<T> obtenerPorTipo(Class<T> tipo) {
    return entityManager()
        .createQuery("SELECT e FROM " + tipo.getSimpleName() + " e", tipo)
        .getResultList();
  }

  public List<Estadistica> obtenerPorFecha(LocalDate fecha) {
    return entityManager()
        .createQuery("SELECT e FROM Estadistica e WHERE e.fechaRegistro = :fecha", Estadistica.class)
        .setParameter("fecha", fecha)
        .getResultList();
  }

  public <T extends Estadistica> List<T> obtenerPorTipoYFecha(Class<T> tipo, LocalDate fecha) {
    return entityManager()
        .createQuery("SELECT e FROM " + tipo.getSimpleName() + " e WHERE e.fechaRegistro = :fecha", tipo)
        .setParameter("fecha", fecha)
        .getResultList();
  }

  public List<Estadistica> obtenerEntreFechas(LocalDate desde, LocalDate hasta) {
    return entityManager()
        .createQuery("SELECT e FROM Estadistica e WHERE e.fechaRegistro BETWEEN :desde AND :hasta ORDER BY e.fechaRegistro",
            Estadistica.class)
        .setParameter("desde", desde)
        .setParameter("hasta", hasta)
        .getResultList();
  }

  public void limpiarTodasLasEstadisticas() {
    entityManager().createQuery("DELETE FROM HechoCategoria").executeUpdate();
    entityManager().createQuery("DELETE FROM HechoProvincia").executeUpdate();
    entityManager().createQuery("DELETE FROM HoraCategoria").executeUpdate();
    entityManager().createQuery("DELETE FROM SolicitudSpamCantidad").executeUpdate();
    entityManager().createQuery("DELETE FROM ColeccionProvincia").executeUpdate();
  }

  // ============ MÉTODOS PARA OBTENER DATOS DE HECHOS (sin guardar) ============

  public List<String> obtenerTodasLasCategorias() {
    return entityManager().createQuery(
            "SELECT DISTINCT h.categoria FROM Hecho h WHERE h.categoria IS NOT NULL AND h.estado != :estadoEliminado",
            String.class)
        .setParameter("estadoEliminado", EstadoHecho.ELIMINADO)
        .getResultList();
  }

  public List<HechoCategoria> obtenerEstadisticasPorCategoria() {
    return entityManager().createQuery(
        "SELECT new ar.edu.utn.frba.dds.models.estadisticas.HechoCategoria(" +
            "CAST(COUNT(h.categoria) AS integer), h.categoria) " +
            "FROM Hecho h " +
            "WHERE h.estado != :estadoEliminado " +
            "GROUP BY h.categoria " +
            "ORDER BY COUNT(h.categoria) DESC",
        HechoCategoria.class
    )
        .setParameter("estadoEliminado", EstadoHecho.ELIMINADO)
        .getResultList();
  }

  public List<HechoProvincia> obtenerProvinciaConMasHechosPorCategoria(String categoria) {
    List<HechoProvincia> results = entityManager().createQuery(
            "SELECT new ar.edu.utn.frba.dds.models.estadisticas.HechoProvincia(" +
                "CAST(COUNT(h) AS integer), h.provincia) " +
                "FROM Hecho h " +
                "WHERE h.categoria = :categoria AND h.estado != :estadoEliminado " +
                "GROUP BY h.provincia " +
                "ORDER BY COUNT(h) DESC",
            HechoProvincia.class
        )
        .setParameter("categoria", categoria)
        .setParameter("estadoEliminado", EstadoHecho.ELIMINADO)
        .setMaxResults(1)
        .getResultList();

    results.forEach(r -> {
      r.setCategoria(categoria);
    });

    return results;
  }


  public List<HoraCategoria> obtenerHoraConMasHechosPorCategoria(String categoria) {
    List<HoraCategoria> results = entityManager().createQuery(
            "SELECT new ar.edu.utn.frba.dds.models.estadisticas.HoraCategoria(" +
                "    CAST(COUNT(h) AS integer), FUNCTION('HOUR', h.fecha)) " +
                "FROM Hecho h " +
                "WHERE h.categoria = :categoria AND h.estado != :estadoEliminado " +
                "GROUP BY FUNCTION('HOUR', h.fecha) " +
                "ORDER BY COUNT(h) DESC ",
            HoraCategoria.class
        )
        .setParameter("categoria", categoria)
        .setParameter("estadoEliminado", EstadoHecho.ELIMINADO)
        .setMaxResults(1)
        .getResultList();

    results.forEach(r -> {
      r.setCategoria(categoria);
    });

    return results;
  }


  public SolicitudSpamCantidad contarSolicitudesSpam() {
    return entityManager().createQuery(
        "SELECT new ar.edu.utn.frba.dds.models.estadisticas.SolicitudSpamCantidad(" +
            "CAST(COUNT(s) AS integer)) " +
            "FROM SolicitudEliminacion s " +
            "WHERE s.esSpam = true",
        SolicitudSpamCantidad.class
    ).getSingleResult();
  }

  public List<ColeccionProvincia> obtenerProvinciasPorColeccion(int coleccionId) {
    return entityManager().createQuery(
            "SELECT new ar.edu.utn.frba.dds.models.estadisticas.ColeccionProvincia(" +
                "c.id, c.titulo, h.provincia, CAST(COUNT(h) AS integer)) " +
                "FROM Coleccion c " +
                "JOIN c.fuente f " +
                "JOIN f.hechosLocales h " +
                "WHERE c.id = :coleccionId AND h.categoria = c.categoria AND h.estado != :estadoEliminado " +
                "GROUP BY c.id, c.titulo, h.provincia " +
                "ORDER BY COUNT(h) DESC",
            ColeccionProvincia.class
        )
        .setParameter("coleccionId", coleccionId)
        .setParameter("estadoEliminado", EstadoHecho.ELIMINADO)
        .getResultList();
  }


}
