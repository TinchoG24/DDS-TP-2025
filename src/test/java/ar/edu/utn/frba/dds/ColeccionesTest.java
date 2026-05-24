package ar.edu.utn.frba.dds;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.dds.models.Coleccion;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.SolicitudEliminacion;
import ar.edu.utn.frba.dds.models.fuentes.*;
import ar.edu.utn.frba.dds.repositorios.RepositorioColecciones;
import ar.edu.utn.frba.dds.repositorios.RepositorioFuentes;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import ar.edu.utn.frba.dds.repositorios.RepositorioSolicitudes;
import ar.edu.utn.frba.dds.models.detectordespam.DetectorBasicoDeSpam;
import ar.edu.utn.frba.dds.models.detectordespam.DetectorDeSpam;
import ar.edu.utn.frba.dds.exceptions.CreacionColeccionInvalidaException;
import ar.edu.utn.frba.dds.models.lecturacsv.FactoryViales;
import ar.edu.utn.frba.dds.models.lecturacsv.LectorCsv;
import io.github.flbulgarelli.jpa.extras.test.SimplePersistenceTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ColeccionesTest implements SimplePersistenceTest {

  @BeforeEach
  void init() {
    entityManager().clear();
  }

  @Test
  @DisplayName("Crear coleccion invalida arroja excepcion")
  void ColeccionInvalida() {
    assertThrows(CreacionColeccionInvalidaException.class,() -> {new Coleccion(null,null,null,null);});
  }

  @Test
  @DisplayName("Crear una colección de Fuente Estática")
  void CrearColeccionDesdeCSV() {
    String rutaArchivo = "./src/test/java/ar/edu/utn/frba/dds/csvFiles/antes/VialesTest.csv";

    LectorCsv lector = new LectorCsv(new FactoryViales(), rutaArchivo);
    lector.setDirectorio("./src/test/java/ar/edu/utn/frba/dds/csvFiles/finales/VialesTest.csv");

    FuenteEstatica fuente = new FuenteEstatica(lector, null);

    Coleccion coleccion = new Coleccion(
        fuente,
        "Colisiones en Neuquén",
        "Hechos de colisiones vehiculares registrados en Neuquén en 2017",
        "Colision vehiculo-vehiculo"
    );

    List<Coleccion> colecciones = new ArrayList<>();
    colecciones.add(coleccion);
    Coleccion encontrada = colecciones.stream()
        .filter(cole -> cole.getTitulo().equals("Colisiones en Neuquén")).findFirst().orElse(null);


    assertNotNull(encontrada);
    assertEquals("Colisiones en Neuquén", encontrada.getTitulo());
    assertEquals("Colision vehiculo-vehiculo", encontrada.getCategoria());
  }

  @Test
  @DisplayName("Navegar hechos de una coleccion a partir de una fuente dinamica")
  void NavegarColeccionAPartirDeUnaFuenteDinamica() {
    FuenteDinamica fuente = new FuenteDinamica();

    Coleccion coleccion = new Coleccion(fuente, "Coleccion De Prueba", "Descripcion de prueba", "Robo");

    Hecho hecho1 = new Hecho("Titulo1", "Provincia1", "tipoLugar1","Descripcion1", "Robo", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho2 = new Hecho("Titulo2", "Provincia2", "TipoLugar2", "Descripcion2", "Robo", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho3 = new Hecho("Titulo3", "Provincia3", "TipoLugar3", "Descripcion3", "Robo", 55.45, 45.55, LocalDateTime.now(), null);
    
    fuente.subirHechoRegistrado(hecho1, null);
    fuente.subirHechoAnonimo(hecho2);
    fuente.subirHechoAnonimo(hecho3);

    assertEquals(3, coleccion.navegar(false).size());
  }

  @Test
  @DisplayName("Navegar Hechos de una coleccion a partir de una fuente proxy")
  void NavegarColeccionAPartirDeUnaFuenteProxy() {

    FuenteMetamapaProxy fuente = mock(FuenteMetamapaProxy.class);

    Hecho hecho1 = new Hecho("Titulo1", "Provincia1", "tipoLugar1","Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho2 = new Hecho("Titulo2", "Provincia2", "TipoLugar2", "Descripcion2", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho3 = new Hecho("Titulo3", "Provincia3", "TipoLugar3", "Descripcion3", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);

    List<Hecho> hechos = new ArrayList<>();
    hechos.add(hecho1);
    hechos.add(hecho2);
    hechos.add(hecho3);

    when(fuente.obtenerHechos()).thenReturn(hechos);

    Coleccion coleccion = new Coleccion(fuente, "Titulo Prueba", "Descripcion prueba", "Categoria");

    assertEquals(3, coleccion.navegar(false).size());
  }

  @Test
  @DisplayName("Navegar Hechos de una coleccion a partir de un servicio de agregacion")
  void navegarColeccionAPartirDeServicioDeAgregacion() {
    ArrayList<FuenteDeDatos> fuentes = new ArrayList<>();

    FuenteDinamica fuenteDinamica = new FuenteDinamica();

    FuenteDinamica fuenteDinamica2 = new FuenteDinamica();

    Hecho hecho1 = new Hecho("Titulo1", "Provincia1", "tipoLugar1","Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho2 = new Hecho("Titulo2", "Provincia2", "TipoLugar2", "Descripcion2", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho3 = new Hecho("Titulo3", "Provincia3", "TipoLugar3", "Descripcion3", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho4 = new Hecho("Titulo4", "Provincia4","TipoLugar4", "Descripcion4", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);

    fuenteDinamica.subirHechoAnonimo(hecho1);
    fuenteDinamica.subirHechoAnonimo(hecho2);
    fuenteDinamica.subirHechoAnonimo(hecho3);

    fuenteDinamica2.subirHechoAnonimo(hecho4);

    fuentes.add(fuenteDinamica);
    fuentes.add(fuenteDinamica2);

    FuenteAgregadora fuenteDeAgregacion = new FuenteAgregadora(fuentes, null);

    Coleccion coleccion = new Coleccion(fuenteDeAgregacion, "Titulo Prueba", "Descripcion prueba", "Categoria");

    assertEquals(4, coleccion.navegar(false).size());
  }

  @Test
  @DisplayName("Navegar coleccion con una solicitud de eliminación aprobada")
  void NavegarColeccionConHechoEliminado() {
    RepositorioFuentes repoFuente = new RepositorioFuentes();
    RepositorioColecciones repoCole = new RepositorioColecciones();
    RepositorioHechos repoHechos = new RepositorioHechos();

    String rutaArchivo = "./src/test/java/ar/edu/utn/frba/dds/csvFiles/antes/VialesTest.csv";
    LectorCsv lector = new LectorCsv(new FactoryViales(), rutaArchivo);
    lector.setDirectorio("./src/test/java/ar/edu/utn/frba/dds/csvFiles/finales/VialesTest.csv");

    FuenteEstatica fuente = new FuenteEstatica(lector, null);

    repoFuente.guardar(fuente);

    Coleccion coleccion = new Coleccion(
        fuente,
        "Colisiones en Neuquén",
        "Hechos de colisiones vehiculares registrados en Neuquén en 2017",
        "Colision vehiculo-vehiculo"
    );

    repoCole.guardar(coleccion);

    List<Hecho> hechos = fuente.obtenerHechos();
    repoHechos.guardarMuchos(hechos);

    Hecho hechoAEliminar = hechos.get(0);

    SolicitudEliminacion solicitud = new SolicitudEliminacion(hechoAEliminar, "Es un error de carga");

    DetectorDeSpam detector = mock(DetectorDeSpam.class);

    RepositorioSolicitudes contexto = new RepositorioSolicitudes();

    when(detector.esSpam(solicitud.getMotivo())).thenReturn(false);

    contexto.guardar(solicitud, detector);

    solicitud.aceptarSolicitud();

    List<Hecho> hechosFiltrados = coleccion.navegar(false);

    assertFalse(hechosFiltrados.contains(hechoAEliminar), "El hecho eliminado no debe aparecer");
  }

  @Test
  @DisplayName("Navegar coleccion con una solicitud de eliminación pendiente") //
  void NavegarColeccionConSolicitudPendiente() {

    FuenteDinamica fuente = new FuenteDinamica();

    Coleccion coleccion = new Coleccion(
        fuente,
        "Colisiones en Neuquén",
        "Hechos de colisiones vehiculares registrados en Neuquén en 2017",
        "Robo"
    );

    Hecho hecho1 = new Hecho("Titulo1", "Provincia1","TipoLugar1", "Descripcion1", "Robo", 55.45, 45.55, LocalDateTime.now(), null);
    fuente.subirHechoAnonimo(hecho1);

    List<Hecho> hechos = fuente.obtenerHechos();
    Hecho hecho = hechos.get(0);

    SolicitudEliminacion solicitud = new SolicitudEliminacion(hecho, "Es un error de carga");

    DetectorBasicoDeSpam detector = new DetectorBasicoDeSpam();

    RepositorioSolicitudes contexto = new RepositorioSolicitudes();

    contexto.guardar(solicitud, detector);

   assertEquals(1, coleccion.navegar(false).size());
  }

  @Test
  @DisplayName("Navegar coleccion con una solicitud de eliminación rechazada")
  void NavegarColeccionConSolicitudRechazada() {
    RepositorioFuentes repoFuente = new RepositorioFuentes();
    RepositorioColecciones repoCole = new RepositorioColecciones();
    RepositorioHechos repoHechos = new RepositorioHechos();

    String rutaArchivo = "./src/test/java/ar/edu/utn/frba/dds/csvFiles/antes/VialesTest.csv";
    LectorCsv lector = new LectorCsv(new FactoryViales(), rutaArchivo);
    lector.setDirectorio("./src/test/java/ar/edu/utn/frba/dds/csvFiles/finales/VialesTest.csv");

    FuenteEstatica fuente = new FuenteEstatica(lector, null);

    repoFuente.guardar(fuente);

    Coleccion coleccion = new Coleccion(
        fuente,
        "Colisiones en Neuquén",
        "Hechos de colisiones vehiculares registrados en Neuquén en 2017",
        "Colision vehiculo-vehiculo"
    );

    repoCole.guardar(coleccion);

    List<Hecho> hechos = fuente.obtenerHechos();

    repoHechos.guardarMuchos(hechos);

    Hecho hechoAEliminar = hechos.get(0);
    SolicitudEliminacion solicitud = new SolicitudEliminacion(hechoAEliminar, "Es un error de carga");

    DetectorDeSpam detector = mock(DetectorDeSpam.class);

    RepositorioSolicitudes repositorioSolicitudes = new RepositorioSolicitudes();

    when(detector.esSpam(solicitud.getMotivo())).thenReturn(false);

    solicitud.rechazarSolicitud();
    repositorioSolicitudes.guardar(solicitud, detector);

    List<Hecho> hechosFiltrados = coleccion.navegar(false);

    assertTrue(hechosFiltrados.contains(hechoAEliminar), "El hecho solicitado a eliminar fue rechazado, por lo tanto debe aparecer");
  }

  @Test
  @DisplayName("Una solicitud de eliminación aprobada tiene efecto en las colecciones," +
      "aún vinculada al agregador")
  public void HechoEliminadoConAgregador(){

    ArrayList<FuenteDeDatos> fuentes = new ArrayList<>();

    FuenteDinamica fuenteDinamica = new FuenteDinamica();

    FuenteDinamica fuenteDinamica2 = new FuenteDinamica();

    Hecho hecho1 = new Hecho("Titulo1", "Provincia1", "tipoLugar1","Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho2 = new Hecho("Titulo2", "Provincia2", "TipoLugar2", "Descripcion2", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho3 = new Hecho("Titulo3", "Provincia3", "TipoLugar3", "Descripcion3", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho4 = new Hecho("Titulo4", "Provincia4","TipoLugar4", "Descripcion4", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);

    fuenteDinamica.subirHechoAnonimo(hecho1);
    fuenteDinamica.subirHechoAnonimo(hecho2);
    fuenteDinamica.subirHechoAnonimo(hecho3);

    fuenteDinamica2.subirHechoAnonimo(hecho4);

    fuentes.add(fuenteDinamica);
    fuentes.add(fuenteDinamica2);

    FuenteAgregadora fuenteDeAgregacion = new FuenteAgregadora(fuentes, null);

    Coleccion coleccion = new Coleccion(fuenteDeAgregacion, "Titulo Prueba", "Descripcion prueba", "Categoria");

    RepositorioSolicitudes contexto = new RepositorioSolicitudes();

    DetectorDeSpam detector = new DetectorBasicoDeSpam();

    SolicitudEliminacion solicitud = new SolicitudEliminacion(hecho1, "Es un error de carga");

    contexto.guardar(solicitud, detector);
    solicitud.aceptarSolicitud();

    assertEquals(3, coleccion.navegar(false).size());
  }
}
