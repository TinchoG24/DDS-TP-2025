package ar.edu.utn.frba.dds;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.dds.models.EstadoSolicitud;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.SolicitudEliminacion;
import ar.edu.utn.frba.dds.models.detectordespam.DetectorBasicoDeSpam;
import ar.edu.utn.frba.dds.models.detectordespam.DetectorDeSpam;
import ar.edu.utn.frba.dds.repositorios.RepositorioSolicitudes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class SolicitudesDeEliminacionTests {


  @Test
  @DisplayName("Aceptar Solicitud de Eliminación")
  void aceptarSolicitud() {
    Hecho hecho = new Hecho();
    hecho.setTitulo("Hecho de prueba");
    hecho.setCategoria("Colision vehiculo-vehiculo");

    SolicitudEliminacion solicitud = new SolicitudEliminacion(hecho, "Motivo de prueba");

    assertEquals(EstadoSolicitud.PENDIENTE, solicitud.getEstado(), "Estado inicial debe ser PENDIENTE");

    solicitud.aceptarSolicitud();

    assertEquals(EstadoSolicitud.APROBADA, solicitud.getEstado(), "Estado debe ser APROBADA tras aceptar la solicitud");
  }

  @Test
  @DisplayName("Rechazar Solicitud de Eliminación")
  void rechazarSolicitud() {
    Hecho hecho = new Hecho();
    hecho.setTitulo("Hecho de prueba");
    hecho.setCategoria("Colision vehiculo-vehiculo");

    SolicitudEliminacion solicitud = new SolicitudEliminacion(hecho, "Motivo de prueba");

    assertEquals(EstadoSolicitud.PENDIENTE, solicitud.getEstado(), "Estado inicial debe ser PENDIENTE");

    DetectorDeSpam detector = mock(DetectorDeSpam.class);

    RepositorioSolicitudes repoSolicitudes = new RepositorioSolicitudes();

    when(detector.esSpam(solicitud.getMotivo())).thenReturn(false);

    repoSolicitudes.guardar(solicitud, new DetectorBasicoDeSpam());
    solicitud.rechazarSolicitud();

    assertTrue(repoSolicitudes.obtenerTodos().isEmpty(), "La lista de solicitudes debería estar vacía luego de eliminar la única solicitud.");
  }
}
