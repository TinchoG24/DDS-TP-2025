package ar.edu.utn.frba.dds;

import static org.junit.jupiter.api.Assertions.*;

import ar.edu.utn.frba.dds.models.Coleccion;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.algoritmos.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.models.filtros.Filtro;
import ar.edu.utn.frba.dds.models.filtros.FiltroLugar;
import ar.edu.utn.frba.dds.repositorios.RepositorioColecciones;
import ar.edu.utn.frba.dds.repositorios.RepositorioFuentes;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import ar.edu.utn.frba.dds.repositorios.RepositorioSolicitudes;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDinamica;
import io.github.flbulgarelli.jpa.extras.test.SimplePersistenceTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;

import java.util.List;

public class ModoDeNavegacionTest implements SimplePersistenceTest {
  FuenteDinamica fuente1;
  FuenteDinamica fuente2;
  private Coleccion coleccion;
  private Hecho hecho1;
  private Hecho hecho2;
  private Hecho hecho3;
  RepositorioSolicitudes contexto;

  @BeforeEach
  void setUp() {
    entityManager().clear();

    fuente1 = new FuenteDinamica();
    fuente2 = new FuenteDinamica();

    coleccion = new Coleccion(fuente1, "Coleccion De Prueba", "Descripcion de prueba", "Categoria", AlgoritmoConsenso.Absoluto);

    hecho1 = new Hecho("Titulo1", "Provincia1", "tipoLugar1", "Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    hecho2 = new Hecho("Titulo2", "Provincia1", "tipoLugar1", "Descripcion2", "Categoria", -55.44, -45.55, LocalDateTime.now(), null);
    hecho3 = new Hecho("Titulo3", "Provincia1", "tipoLugar1", "Descripcion3", "Categoria", 53.43, 43.55, LocalDateTime.now(), null);

    contexto = new RepositorioSolicitudes();
  }

  @Test
  @DisplayName("Modo de navegación irrestricto sin filtros")
  void NavegarIrrestricto(){

    RepositorioFuentes repoFuente = new RepositorioFuentes();
    repoFuente.guardar(fuente1);

    fuente1.subirHechoAnonimo(hecho1);
    fuente1.subirHechoAnonimo(hecho2);
    fuente1.subirHechoAnonimo(hecho3);

    assertEquals(3, coleccion.navegar(false).size());

    RepositorioHechos repoHecho = new RepositorioHechos();
    repoHecho.eliminar(hecho1);
    repoHecho.eliminar(hecho2);
    repoHecho.eliminar(hecho3);

    repoFuente.eliminar(fuente1);
    repoFuente.eliminar(fuente2);
 }

 @Test
 @DisplayName("Modo de navegación irrestricto con filtros")
 void NavegarIrrestrictoConFiltros(){

   List<Filtro> filtros = new ArrayList<>();
   filtros.add(new FiltroLugar(55.45, 45.55));

   RepositorioFuentes repoFuente = new RepositorioFuentes();
   repoFuente.guardar(fuente1);

   fuente1.subirHechoAnonimo(hecho1);
   fuente1.subirHechoAnonimo(hecho2);
   fuente1.subirHechoAnonimo(hecho3);

   assertEquals(1, coleccion.navegarConFiltros(filtros, false).size());

   RepositorioHechos repoHecho = new RepositorioHechos();
   repoHecho.eliminar(hecho1);
   repoHecho.eliminar(hecho2);
   repoHecho.eliminar(hecho3);
   repoFuente.eliminar(fuente1);
 }

 @Test
 @DisplayName("Modo de navegación consensuado sin filtros y hay consenso")
 void NavegarConsensuadoSinFiltros() {

    RepositorioFuentes repoFuente = new RepositorioFuentes();
    repoFuente.guardar(fuente1);
    repoFuente.guardar(fuente2);

    fuente1.subirHechoAnonimo(hecho1);
    fuente1.subirHechoAnonimo(hecho2);
    fuente1.subirHechoAnonimo(hecho3);

    fuente2.subirHechoAnonimo(hecho1);
    fuente2.subirHechoAnonimo(hecho2);

    Coleccion col = new Coleccion(fuente1, "Coleccion De Prueba", "Descripcion de prueba", "Categoria de prueba", AlgoritmoConsenso.Absoluto);

    RepositorioColecciones repoColecciones = new RepositorioColecciones();

    repoColecciones.guardar(col);

    col.consensuarColeccion();

    assertEquals(2, col.navegar(true).size());

    repoColecciones.eliminar(col);

    RepositorioHechos repoHecho = new RepositorioHechos();

    repoFuente.eliminar(fuente1);
    repoFuente.eliminar(fuente2);

    repoHecho.eliminar(hecho1);
    repoHecho.eliminar(hecho2);
    repoHecho.eliminar(hecho3);
 }

 @Test
 @DisplayName("Modo de navegación consensuado con filtros y hay consenso")
 void NavegarConsensuadoConFiltros() {

   List<Filtro> filtros = new ArrayList<>();
   filtros.add(new FiltroLugar(55.45, 45.55));

   RepositorioFuentes repoFuente = new RepositorioFuentes();
   repoFuente.guardar(fuente1);
   repoFuente.guardar(fuente2);

   fuente1.subirHechoAnonimo(hecho1);
   fuente1.subirHechoAnonimo(hecho2);
   fuente1.subirHechoAnonimo(hecho3);

   fuente2.subirHechoAnonimo(hecho1);
   fuente2.subirHechoAnonimo(hecho2);

   Coleccion col = new Coleccion(fuente1, "Coleccion De Prueba", "Descripcion de prueba", "Categoria de prueba", AlgoritmoConsenso.Absoluto);

   col.consensuarColeccion();

   assertEquals(1, col.navegarConFiltros(filtros, true).size());

   RepositorioHechos repoHecho = new RepositorioHechos();
   repoHecho.eliminar(hecho1);
   repoHecho.eliminar(hecho2);
   repoHecho.eliminar(hecho3);

   repoFuente.eliminar(fuente1);
   repoFuente.eliminar(fuente2);
 }
}
