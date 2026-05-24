package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.models.Coleccion;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.filtros.*;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDinamica;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;
import io.github.flbulgarelli.jpa.extras.test.SimplePersistenceTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FiltrosTest {
  Coleccion coleccion;
  FuenteDinamica fuente;

  @BeforeEach
  void init(){
    fuente = new FuenteDinamica();
    coleccion = new Coleccion(fuente, "Titulo Prueba", "Descripcion Prueba", "Categoria");
  }

  @Test
  @DisplayName("Navegar Con FiltroLugar")
  void NavegarConFiltroLugar() {
    Hecho hecho1 = new Hecho("Titulo1", "Provincia1", "tipoLugar1","Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho2 = new Hecho("Titulo2", "Provincia2", "TipoLugar2", "Descripcion2", "Categoria", 70.65, 25.65, LocalDateTime.now(), null);
    Hecho hecho3 = new Hecho("Titulo3", "Provincia3", "TipoLugar3", "Descripcion3", "Categoria", -12.15, -45.35, LocalDateTime.now(), null);


    fuente.subirHechoAnonimo(hecho1);
    fuente.subirHechoAnonimo(hecho2);
    fuente.subirHechoAnonimo(hecho3);

    List<Filtro> filtros = new ArrayList<>();
    filtros.add(new FiltroLugar(55.45, 45.55));

    assertEquals(1,coleccion.navegarConFiltros(filtros, false).size());
  }

  @Test
  @DisplayName("Navegar Con FiltroFechaHecho")
  void NavegarConFiltroFechaHecho() {
    Hecho hecho1 = new Hecho("Titulo1", "Provincia1", "tipoLugar1", "Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.of(2005, 5, 26, 0, 0), null);
    Hecho hecho2 = new Hecho("Titulo2", "Provincia2", "tipoLugar2", "Descripcion2", "Categoria", 60.45, 45.55, LocalDateTime.of(2005, 5, 26, 0,0), null);
    Hecho hecho3 = new Hecho("Titulo3", "Provincia3", "tipoLugar3", "Descripcion3", "Categoria", 70.45, 15.55, LocalDateTime.now(), null);

    fuente.subirHechoAnonimo(hecho1);
    fuente.subirHechoAnonimo(hecho2);
    fuente.subirHechoAnonimo(hecho3);

    List<Filtro> filtros = new ArrayList<>();
    filtros.add(new FiltroFechaHecho(LocalDateTime.of(2005, 5, 25, 0, 0), LocalDateTime.of(2005, 5, 27, 0, 0)));

    assertEquals(2,coleccion.navegarConFiltros(filtros, false).size());
  }

  @Test
  @DisplayName("Navegar Con FiltroTitulo")
  void NavegarConFiltroTitulo() {
    Hecho hecho1 = new Hecho("Titulo1", "Provincia1", "tipoLugar1", "Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho2 = new Hecho("Titulo2", "Provincia2", "tipoLugar2", "Descripcion2", "Categoria", 60.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho3 = new Hecho("Titulo3", "Provincia3", "tipoLugar3", "Descripcion3", "Categoria", 70.45, 15.55, LocalDateTime.now(), null);

    fuente.subirHechoAnonimo(hecho1);
    fuente.subirHechoAnonimo(hecho2);
    fuente.subirHechoAnonimo(hecho3);

    List<Filtro> filtros = new ArrayList<>();
    filtros.add(new FiltroTitulo("Titulo1"));

    assertEquals(1,coleccion.navegarConFiltros(filtros, false).size());
  }

  @Test
  @DisplayName("Navegar Con FiltroFechaCarga")
  void NavegarConFiltroFechaCarga() {
    LocalDateTime fecha = LocalDateTime.of(2005, 5, 26, 0, 0);

    Hecho hecho1 = new Hecho("Titulo1", "Provincia1", "tipoLugar1","Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), fecha);
    Hecho hecho2 = new Hecho("Titulo2", "Provincia2", "tipoLugar2", "Descripcion2", "Categoria", 60.45, 45.55, LocalDateTime.now(), fecha);
    Hecho hecho3 = new Hecho("Titulo3", "Provincia3", "tipoLugar3","Descripcion3", "Categoria", 70.45, 15.55, LocalDateTime.now(), fecha);


    fuente.subirHechoAnonimo(hecho1);
    fuente.subirHechoAnonimo(hecho2);
    fuente.subirHechoAnonimo(hecho3);

    List<Filtro> filtros = new ArrayList<>();
    filtros.add(new FiltroFechaCarga(LocalDateTime.of(2005, 5, 25, 0, 0), LocalDateTime.of(2005, 5, 27, 0, 0)));

    System.out.println("fecha: original "+ fecha + "\n 1: " + hecho1.fechaDeCarga + "\n 2: " + hecho2.fechaDeCarga + "\n3: " + hecho3.fechaDeCarga);

    assertEquals(3, coleccion.navegarConFiltros(filtros, false).size());
  }
}
