package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.SolicitudEliminacion;
import ar.edu.utn.frba.dds.models.detectordespam.DetectorBasicoDeSpam;
import ar.edu.utn.frba.dds.models.detectordespam.DetectorDeSpam;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

public class DetectorSpamTest  {
  public DetectorDeSpam detectorPosta = new DetectorBasicoDeSpam();
  public DetectorDeSpam detectorExterno = mock(DetectorDeSpam.class);

  @BeforeEach
  void init() {
  }

  @Test
  @DisplayName("Detecta spam en solicitudes de eliminacion con menos de 5 palabras")
  void noSeAgreganSolicitudesDeEliminacionQueSeanSpamMenos5Palabras() {

    Hecho hecho = new Hecho("Titulo", "Provincia", "tipoLugar", "Descripcion", "Colision", 55.45, 45.55, LocalDateTime.now(), null);

    SolicitudEliminacion solicitudSpam = new SolicitudEliminacion(hecho, " a a a a ");

    assertTrue(detectorPosta.esSpam(solicitudSpam.getMotivo()));
  }

  @Test
  @DisplayName("Detecta spam en solicitudes con palabras prohibidas")
  void noSeAgreganSolicitudesConPalabrasProhibidas() {

    Hecho hecho = new Hecho("Titulo", "Provincia", "tipoLugar", "Descripcion", "Colision", 55.45, 45.55, LocalDateTime.now(), null);

    SolicitudEliminacion solicitudSpam = new SolicitudEliminacion(hecho, "gratis");

    assertTrue(detectorPosta.esSpam(solicitudSpam.getMotivo()));
  }

  @Test
  @DisplayName("Detecta spam en solicitudes de eliminacion por letras repetidas")
  void noSeAgreganSolicitudesDeEliminacionQueSeanSpam() {

    Hecho hecho = new Hecho("Titulo", "Provincia", "tipoLugar","Descripcion", "Colision", 55.45, 45.55, LocalDateTime.now(), null);

    SolicitudEliminacion solicitudSpam = new SolicitudEliminacion(hecho, "aaaaaa");

    assertTrue(detectorPosta.esSpam(solicitudSpam.getMotivo()));
  }

  @Test
  @DisplayName("No detecta spam en solicitud que no es spam")
  void SeAgreganSolicitudQueNoEsSpam() {

    Hecho hecho = new Hecho("Titulo", "Provincia", "tipoLugar","Descripcion", "Colision", 55.45, 45.55, LocalDateTime.now(), null);

    SolicitudEliminacion solicitudSpam = new SolicitudEliminacion(hecho, "El hecho no representa lo sucedido.");

    assertFalse(detectorPosta.esSpam(solicitudSpam.getMotivo()));
  }
}
