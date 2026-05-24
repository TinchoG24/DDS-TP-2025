package ar.edu.utn.frba.dds;

import static org.junit.jupiter.api.Assertions.*;

import ar.edu.utn.frba.dds.models.Coleccion;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.algoritmos.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.repositorios.RepositorioFuentes;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDinamica;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import io.github.flbulgarelli.jpa.extras.test.SimplePersistenceTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

public class  AlgoritmosConsensoTest implements SimplePersistenceTest {
  FuenteDinamica fuente1;
  FuenteDinamica fuente2;
  FuenteDinamica fuente3;
  Hecho hecho1;
  Hecho hecho2;
  Hecho hecho3;

  @BeforeEach
  public void iniciar(){
    fuente1 = new FuenteDinamica();
    fuente2 = new FuenteDinamica();
    fuente3 = new FuenteDinamica();

    hecho1 = new Hecho("Titulo1", "Provincia1", "tipoLugar1", "Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    hecho2 = new Hecho("Titulo2", "Provincia2", "tipoLugar2", "Descripcion2", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    hecho3 = new Hecho("Titulo3", "Provincia3", "tipoLugar3","Descripcion3", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);

    entityManager().clear();
  }

  @Test
  @DisplayName("Crear una coleccion con algoritmo no arroja error")
  public void CrearColeccionConAlgoritmo() {

    fuente1 = new FuenteDinamica();


    fuente1.subirHechoRegistrado(hecho1, null);
    fuente1.subirHechoAnonimo(hecho2);
    fuente1.subirHechoAnonimo(hecho3);

    assertDoesNotThrow(() -> new Coleccion(fuente1, "Prueba", "prueba", "prueba", AlgoritmoConsenso.MayoriaSimple));

  }

  @Test
  @DisplayName("Se puede consensar una coleccion por Absoluto")
  public void SeConsensaAlgoritmoAbsoluto() {

    RepositorioHechos repoHecho = new RepositorioHechos();
    fuente1.subirHechoRegistrado(hecho1, null);
    fuente3.subirHechoRegistrado(hecho1, null);
    fuente1.subirHechoAnonimo(hecho2);
    fuente1.subirHechoAnonimo(hecho3);

    Hecho hechoCopia =  repoHecho.buscarPorid(hecho1.getId());
    fuente2.subirHechoRegistrado(hechoCopia, null);

    RepositorioFuentes repo = new RepositorioFuentes();

    repo.guardar(fuente2);
    repo.guardar(fuente1);
    repo.guardar(fuente3);

    Coleccion colec = new Coleccion(fuente2, "Prueba", "prueba", "prueba", AlgoritmoConsenso.Absoluto);

    colec.consensuarColeccion();

    assertEquals(1 , colec.navegar(true).size());
    repo.eliminar(fuente1);
    repo.eliminar(fuente2);
    repo.eliminar(fuente3);
  }

  @Test
  @DisplayName("No se puede consensar una coleccion por Absoluto")
  public void NoSeConsensaAlgoritmoAbsoluto() {

    fuente1.subirHechoRegistrado(hecho1, null);
    fuente1.subirHechoAnonimo(hecho2);
    fuente1.subirHechoAnonimo(hecho3);
    fuente2.subirHechoRegistrado(hecho1, null);

    RepositorioFuentes repo = new RepositorioFuentes();

    repo.guardar(fuente2);
    repo.guardar(fuente1);
    repo.guardar(fuente3);

    Coleccion colec = new Coleccion(fuente2, "Prueba", "prueba", "prueba", AlgoritmoConsenso.Absoluto);

    colec.consensuarColeccion();

    assertEquals(0, colec.navegar(true).size());
    repo.eliminar(fuente1);
    repo.eliminar(fuente2);
    repo.eliminar(fuente3);
  }

  @Test
  @DisplayName("Se puede consensar una coleccion por Mayoria Simple")
  public void SeConsensaAlgoritmoMayoriaSimple() {

    fuente1.subirHechoRegistrado(hecho1, null);
    fuente1.subirHechoAnonimo(hecho2);
    fuente1.subirHechoAnonimo(hecho3);
    fuente2.subirHechoRegistrado(hecho1, null);

    RepositorioFuentes repo = new RepositorioFuentes();

    repo.guardar(fuente2);
    repo.guardar(fuente1);
    repo.guardar(fuente3);

    Coleccion colec = new Coleccion(fuente2, "Prueba", "prueba", "prueba", AlgoritmoConsenso.MayoriaSimple);

    colec.consensuarColeccion();

    assertEquals(1 , colec.navegar(true).size());
    repo.eliminar(fuente1);
    repo.eliminar(fuente2);
    repo.eliminar(fuente3);
  }

  @Test
  @DisplayName("No se puede consensar una coleccion por Mayoria Simple")
  public void NoSeConsensaAlgoritmoMayoriaSimple() {

    fuente1.subirHechoAnonimo(hecho2);
    fuente1.subirHechoAnonimo(hecho3);
    fuente3.subirHechoAnonimo(hecho3);
    fuente2.subirHechoRegistrado(hecho1, null);

    RepositorioFuentes repo = new RepositorioFuentes();

    repo.guardar(fuente2);
    repo.guardar(fuente1);
    repo.guardar(fuente3);

    Coleccion colec = new Coleccion(fuente2, "Prueba", "prueba", "prueba", AlgoritmoConsenso.MayoriaSimple);

    colec.consensuarColeccion();

    assertEquals(0, colec.navegar(true).size());
    repo.eliminar(fuente1);
    repo.eliminar(fuente2);
    repo.eliminar(fuente3);
  }

  @Test
  @DisplayName("Se puede consensar una coleccion por Multiples Menciones")
  public void SeConsensaAlgoritmoMultiplesMenciones() {

    fuente1.subirHechoRegistrado(hecho1, null);
    fuente1.subirHechoAnonimo(hecho2);
    fuente1.subirHechoAnonimo(hecho3);
    fuente2.subirHechoRegistrado(hecho1, null);
    fuente3.subirHechoRegistrado(hecho1, null);

    RepositorioFuentes repo = new RepositorioFuentes();

    repo.guardar(fuente2);
    repo.guardar(fuente1);
    repo.guardar(fuente3);

    Coleccion colec = new Coleccion(fuente2, "Prueba", "prueba", "prueba", AlgoritmoConsenso.MultiplesMenciones);

    colec.consensuarColeccion();

    assertEquals(1, colec.navegar(true).size());
    repo.eliminar(fuente1);
    repo.eliminar(fuente2);
    repo.eliminar(fuente3);
  }

  @Test
  @DisplayName("No se puede consensuar una coleccion por Multiples Menciones")
  public void NoSeConsensaAlgoritmoMultiplesMenciones() {

    fuente1.subirHechoAnonimo(hecho2);
    fuente1.subirHechoAnonimo(hecho3);
    fuente2.subirHechoRegistrado(hecho1, null);

    RepositorioFuentes repo = new RepositorioFuentes();

    repo.guardar(fuente2);
    repo.guardar(fuente1);
    repo.guardar(fuente3);

    Coleccion colec = new Coleccion(fuente2, "Prueba", "prueba", "prueba", AlgoritmoConsenso.MultiplesMenciones);

    colec.consensuarColeccion();

    assertEquals(0, colec.navegar(true).size());
    repo.eliminar(fuente1);
    repo.eliminar(fuente2);
    repo.eliminar(fuente3);
  }
}
