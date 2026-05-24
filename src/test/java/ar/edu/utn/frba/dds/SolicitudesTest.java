package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.SolicitudEliminacion;
import ar.edu.utn.frba.dds.models.detectordespam.DetectorDeSpam;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import ar.edu.utn.frba.dds.repositorios.RepositorioSolicitudes;
import ar.edu.utn.frba.dds.models.detectordespam.DetectorBasicoDeSpam;
import io.github.flbulgarelli.jpa.extras.test.SimplePersistenceTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SolicitudesTest implements SimplePersistenceTest {

  @BeforeEach
  void init() {
    entityManager().clear();
  }

  @Test
  @DisplayName("Administrador acepta una solicitud de eliminacion")
  void administradorAceptaUnaSolicitud() {
    RepositorioSolicitudes repoSolicitudes = new RepositorioSolicitudes();
    RepositorioHechos repositorioHechos = new RepositorioHechos();

    Hecho hecho1 = new Hecho("Titulo1", "Provincia1","TipoLugar1", "Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);

    SolicitudEliminacion solicitudAceptar = new SolicitudEliminacion(hecho1, "Quiero eliminar este hecho, me parece ofensivo");

    repositorioHechos.guardar(hecho1);

    solicitudAceptar.aceptarSolicitud();
    DetectorBasicoDeSpam detector = new DetectorBasicoDeSpam();

    assertFalse(detector.esSpam(solicitudAceptar.getMotivo()));

    repoSolicitudes.guardar(solicitudAceptar, new DetectorBasicoDeSpam());

    assertEquals(1, repoSolicitudes.solicitudesAprobadas().size());

    repoSolicitudes.eliminar(solicitudAceptar);
    repositorioHechos.eliminar(hecho1);
  }

  @Test
  @DisplayName("Administrador rechaza una solicitud")
  void administradorRechazaUnaSolicitud() {
    RepositorioHechos repoHecho = new RepositorioHechos();
    RepositorioSolicitudes repoSolicitudes = new RepositorioSolicitudes();

    Hecho hecho1 = new Hecho("Titulo1", "Provincia1","TipoLugar1", "Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    repoHecho.guardar(hecho1);

    SolicitudEliminacion solicitudAceptar = new SolicitudEliminacion(hecho1, "Quiero eliminar este hecho, me parece ofensivo");
    solicitudAceptar.rechazarSolicitud();

    DetectorDeSpam detector = mock(DetectorDeSpam.class);

    when(detector.esSpam(solicitudAceptar.getMotivo())).thenReturn(false);

    repoSolicitudes.guardar(solicitudAceptar , detector);

    assertEquals(0, repoSolicitudes.solicitudesAprobadas().size());
  }
}
