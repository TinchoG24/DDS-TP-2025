package db;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.SolicitudEliminacion;
import ar.edu.utn.frba.dds.models.detectordespam.DetectorBasicoDeSpam;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import ar.edu.utn.frba.dds.repositorios.RepositorioSolicitudes;
import io.github.flbulgarelli.jpa.extras.test.SimplePersistenceTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.persistence.NoResultException;

import static org.junit.jupiter.api.Assertions.*;

public class SolicitudesTest implements SimplePersistenceTest {
  RepositorioSolicitudes repoSoli;
  SolicitudEliminacion soli;
  Hecho hecho;


  @BeforeEach
  void setUp() {
    entityManager().clear();

    hecho = new Hecho();
    hecho.setTitulo("Hecho de prueba");
    hecho.setCategoria("Colision vehiculo-vehiculo");
    hecho.setDescripcion("Hecho de prueba de test anashe");
    repoSoli = new RepositorioSolicitudes();
    soli = new SolicitudEliminacion(hecho, "Motivo de prueba de test anashe");
  }

  @Test
  void contextUp() {
    assertNotNull(entityManager());
  }

  @Test
  void sePersisteUnaSolicitud() {
    RepositorioHechos repoHecho = new RepositorioHechos();

    repoHecho.guardar(hecho);
    repoSoli.guardar(soli, new DetectorBasicoDeSpam());

    assertEquals(1, repoSoli.obtenerTodos().size());
    assertEquals(soli.getId(), repoSoli.obtenerTodos().get(0).getId());

    repoSoli.eliminar(soli);
    repoHecho.eliminar(hecho);
  }

  @Test
  void seEliminaUnaSolicitud() {
    RepositorioHechos repoHecho = new RepositorioHechos();

    repoHecho.guardar(hecho);
    repoSoli.guardar(soli, new DetectorBasicoDeSpam());


    repoSoli.eliminar(soli);

    assertEquals(0, repoSoli.obtenerTodos().size());
    assertThrows(NoResultException.class, () -> repoSoli.buscarPorId(soli.getId()));

    repoHecho.eliminar(hecho);
  }

  @Test
  void sePuedeObtenerHechoDeUnaSolicitudPersistida(){
    RepositorioHechos repoHecho = new RepositorioHechos();

    repoHecho.guardar(hecho);
    repoSoli.guardar(soli, new DetectorBasicoDeSpam());

    assertEquals(hecho.getId(), repoSoli.buscarPorId(soli.getId()).getHecho().getId());

    repoSoli.eliminar(soli);
    repoHecho.eliminar(hecho);
  }
}
