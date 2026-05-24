package ar.edu.utn.frba.dds.repositorios;

import ar.edu.utn.frba.dds.models.EstadoSolicitud;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.SolicitudEliminacion;
import ar.edu.utn.frba.dds.models.detectordespam.DetectorDeSpam;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;
import java.util.ArrayList;
import java.util.List;

public class RepositorioSolicitudes implements WithSimplePersistenceUnit {

  public void guardar(SolicitudEliminacion soli, DetectorDeSpam detector) {
    soli.setEsSpam(detector.esSpam(soli.getMotivo()));

    entityManager().persist(soli);
  }

  public List<SolicitudEliminacion> obtenerTodos() {
    return entityManager().createQuery("from SolicitudEliminacion",
        SolicitudEliminacion.class).getResultList();
  }

  public List<SolicitudEliminacion> obtenerPendientes() {
    return this.obtenerTodos().stream().filter(solicitud ->
        solicitud.getEstado() == EstadoSolicitud.PENDIENTE).toList();
  }

  public List<SolicitudEliminacion> solicitudesAprobadas() {
    return obtenerTodos().stream().filter((solicitud) ->
        solicitud.getEstado() == EstadoSolicitud.APROBADA).toList();
  }

  public List<Hecho> hechosConSolicitudesAprobadas() {
    List<SolicitudEliminacion> solicitudesFiltradas = this.solicitudesAprobadas()
        .stream()
        .filter((sol) -> sol.getEstado() == EstadoSolicitud.APROBADA).toList();

    List<Hecho> hechosFiltrados = new ArrayList<>();
    for (SolicitudEliminacion sol : solicitudesFiltradas) {
      hechosFiltrados.add(sol.getHecho());
    }
    return hechosFiltrados;
  }

  public SolicitudEliminacion buscarPorId(int id) {
    return entityManager().createQuery("from SolicitudEliminacion where id = :id",
            SolicitudEliminacion.class)
        .setParameter("id", id)
        .getSingleResult();
  }

  public void eliminar(SolicitudEliminacion solicitud) {
    entityManager().remove(solicitud);
  }
}

