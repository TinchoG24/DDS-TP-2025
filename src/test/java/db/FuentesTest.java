package db;

import ar.edu.utn.frba.dds.models.Hecho;
import static org.junit.jupiter.api.Assertions.*;

import ar.edu.utn.frba.dds.models.fuentes.FuenteAgregadora;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDeDatos;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDinamica;
import ar.edu.utn.frba.dds.repositorios.RepositorioFuentes;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import io.github.flbulgarelli.jpa.extras.test.SimplePersistenceTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.persistence.NoResultException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class FuentesTest implements SimplePersistenceTest {
  RepositorioFuentes repoFuente;
  Hecho hecho1;
  FuenteDinamica fuenteD;

  @BeforeEach
  public void setUp() {
    entityManager().clear();

    repoFuente = new RepositorioFuentes();
    hecho1 = new Hecho("Titulo1", "Provincia1", "tipoLugar1","Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    fuenteD = new FuenteDinamica();
  }

  @Test
  void persistenciaDeFuentes(){
    RepositorioHechos repoHecho = new RepositorioHechos();

    fuenteD.subirHechoAnonimo(hecho1);

    repoFuente.guardar(fuenteD);

    assertEquals(1, repoFuente.obtenerTodos().size());

    FuenteDeDatos fuent = repoFuente.buscarPorId(fuenteD.getId());

    assertEquals(1, fuent.obtenerHechos().size());

    repoHecho.eliminar(hecho1);
    repoFuente.eliminar(fuenteD);
  }

  @Test
  void eliminarFuente() {
    FuenteDinamica fuente = new FuenteDinamica();
    RepositorioHechos repoHecho = new RepositorioHechos();

    fuente.subirHechoAnonimo(hecho1);

    repoFuente.guardar(fuente);

    assertEquals(1, repoFuente.obtenerTodos().size());

    repoFuente.eliminar(fuente);
    repoHecho.eliminar(hecho1);

    assertEquals(0, repoFuente.obtenerTodos().size());
    assertThrows(NoResultException.class, () -> repoFuente.buscarPorId(fuente.getId()));
  }

  @Test
  public void buscarFuenteTraeLosHechos() {

    fuenteD.subirHechoAnonimo(hecho1);

    repoFuente.guardar(fuenteD);

    assertEquals(1, repoFuente.obtenerTodos().size());

    FuenteDeDatos otraFuente = repoFuente.buscarPorId(fuenteD.getId());

    assertEquals(1, otraFuente.obtenerHechos().size());
    assertEquals(hecho1.getId(), otraFuente.obtenerHechos().get(0).getId());

    repoFuente.eliminar(fuenteD);
  }

  @Test
  void eliminarFuenteEliminaLosHechos() {
    RepositorioHechos repoHechos = new RepositorioHechos();

    Hecho hecho1 = new Hecho("Titulo1", "Provincia1", "tipoLugar1","Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);

    fuenteD.subirHechoAnonimo(hecho1);
    repoFuente.guardar(fuenteD);

    assertEquals(1, repoHechos.obtenerTodos().size());

    repoFuente.eliminar(fuenteD);
    repoHechos.eliminar(hecho1);

    assertEquals(0, repoHechos.obtenerTodos().size());
    assertThrows(NoResultException.class, () -> repoHechos.buscarPorid(fuenteD.getId()));
  }

  @Test
  void utilizarAgregadoraNoCopiaHechos() {
    FuenteDinamica fuente2 = new FuenteDinamica();
    RepositorioHechos repoHechos = new RepositorioHechos();


    Hecho hecho2 = new Hecho("Titulo1", "Provincia1", "tipoLugar1","Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);

    fuenteD.subirHechoAnonimo(hecho1);
    fuente2.subirHechoAnonimo(hecho2);

    repoFuente.guardar(fuenteD);
    repoFuente.guardar(fuente2);

    assertEquals(2, repoHechos.obtenerTodos().size());

    List<FuenteDeDatos> fuentes = new ArrayList<>();

    fuentes.add(fuenteD);
    fuentes.add(fuente2);

    FuenteAgregadora agregadora = new FuenteAgregadora(fuentes, null);

    repoFuente.guardar(agregadora);

    assertEquals(2, repoHechos.obtenerTodos().size());
    assertEquals(2, agregadora.obtenerHechos().size());

    repoFuente.eliminar(agregadora);
    repoFuente.eliminar(fuente2);
    repoFuente.eliminar(fuenteD);
    repoHechos.eliminar(hecho1);
    repoHechos.eliminar(hecho2);
  }
}
