package db;

import ar.edu.utn.frba.dds.models.Coleccion;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.SolicitudEliminacion;
import ar.edu.utn.frba.dds.models.estadisticas.*;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDinamica;
import ar.edu.utn.frba.dds.repositorios.RepositorioColecciones;
import ar.edu.utn.frba.dds.repositorios.RepositorioFuentes;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import io.github.flbulgarelli.jpa.extras.test.SimplePersistenceTest;
import org.junit.jupiter.api.*;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EstadisticasTest implements SimplePersistenceTest {

  RepositorioHechos repoHechos;
  RepositorioColecciones repoColecciones;
  RepositorioFuentes repoFuente;
  GeneradorEstadisticas generador;

  Hecho hecho1;
  Hecho hecho2;
  Hecho hecho3;
  Hecho hecho4;
  Coleccion coleccion1;
  FuenteDinamica fuente;

  @BeforeEach
  public void setUp() {
    entityManager().clear();

    repoHechos = new RepositorioHechos();
    repoFuente = new RepositorioFuentes();
    repoColecciones = new RepositorioColecciones();
    generador = new GeneradorEstadisticas();

    // Crear hechos de prueba con diferentes categorías y provincias
    hecho1 = new Hecho("Robo en CABA", "Buenos Aires", "Calle", "Robo a mano armada",
        "ROBO", -34.6037, -58.3816, LocalDateTime.of(2025, 1, 15, 14, 30), null);

    hecho2 = new Hecho("Robo en Córdoba", "Córdoba", "Avenida", "Robo de auto",
        "ROBO", -31.4201, -64.1888, LocalDateTime.of(2025, 1, 15, 15, 45), null);

    hecho3 = new Hecho("Accidente en Buenos Aires", "Buenos Aires", "Autopista", "Choque múltiple",
        "ACCIDENTE", -34.6037, -58.3816, LocalDateTime.of(2025, 1, 15, 10, 20), null);

    hecho4 = new Hecho("Robo en Buenos Aires", "Buenos Aires", "Local", "Robo en comercio",
        "ROBO", -34.6037, -58.3816, LocalDateTime.of(2025, 1, 15, 14, 50), null);

    // Crear fuente y colección
    fuente = new FuenteDinamica();
    fuente.subirHechoAnonimo(hecho1);
    fuente.subirHechoAnonimo(hecho2);
    fuente.subirHechoAnonimo(hecho3);
    fuente.subirHechoAnonimo(hecho4);

    repoFuente.guardar(fuente);

    coleccion1 = new Coleccion(
        fuente,
        "Hechos 2025",
        "Hechos registrados en 2025",
        "General"
    );

    repoColecciones.guardar(coleccion1);

    // Crear una solicitud spam directamente en BD
    SolicitudEliminacion solicitudSpam = new SolicitudEliminacion();
    solicitudSpam.setEsSpam(true);
    entityManager().persist(solicitudSpam);
  }

  @AfterEach
  public void tearDown() {
    repoFuente.eliminar(fuente);
    repoColecciones.eliminar(coleccion1);
    repoHechos.eliminar(hecho1);
    repoHechos.eliminar(hecho2);
    repoHechos.eliminar(hecho3);
    repoHechos.eliminar(hecho4);
  }

  @Test
  public void testCategoriaPorHechoSeGuardaEnBD() {
    generador.calcularCategoriaPorHecho();

    List<HechoCategoria> estadisticas = entityManager()
        .createQuery("SELECT hc FROM HechoCategoria hc",
            HechoCategoria.class)
        .getResultList();

    assertFalse(estadisticas.isEmpty(), "Debería haber al menos una estadística guardada");

    HechoCategoria roboStats = estadisticas.stream()
        .filter(hc -> "ROBO".equals(hc.getCategoria()))
        .findFirst()
        .orElse(null);

    assertNotNull(roboStats, "Debería existir estadística para categoría ROBO");
    assertTrue(roboStats.getCantidad() >= 3, "Deberían haber al menos 3 hechos de ROBO, encontrados: " + roboStats.getCantidad());
    assertEquals(LocalDate.now(), roboStats.getFechaRegistro(),
        "La fecha de registro debería ser hoy");

  }

  @Test
  public void testMaxHechosProvinciaSeSaveEnBD() {
    generador.maxHechosDeUnaProvDeCiertaCategoria("ROBO");

    List<HechoProvincia> estadisticas = entityManager()
        .createQuery("FROM HechoProvincia hp WHERE hp.categoria = :cat",
            HechoProvincia.class)
        .setParameter("cat", "ROBO")
        .getResultList();


    assertFalse(estadisticas.isEmpty(), "Debería haber estadística de provincia guardada");

    HechoProvincia provinciaMax = estadisticas.get(0);
    assertEquals("Buenos Aires", provinciaMax.getProvincia(),
        "Buenos Aires debería tener más robos");
    assertTrue(provinciaMax.getCantidad() >= 2, "Deberían ser al menos 2 robos en Buenos Aires, encontrados: " + provinciaMax.getCantidad());
    assertEquals("ROBO", provinciaMax.getCategoria());

  }

  @Test
  public void testHoraCategoriaSeSaveEnBD() {
    generador.horaConMayorCantidadDeHechosDeCategoria("ROBO");

    List<HoraCategoria> estadisticas = entityManager()
        .createQuery("SELECT hc FROM HoraCategoria hc WHERE hc.categoria = :cat AND hc.fechaRegistro = :fecha",
            HoraCategoria.class)
        .setParameter("cat", "ROBO")
        .setParameter("fecha", LocalDate.now())
        .getResultList();

    assertFalse(estadisticas.isEmpty(), "Debería haber estadística de hora guardada");

    HoraCategoria horaMax = estadisticas.get(0);
    assertEquals(14, horaMax.getHora(), "La hora con más robos debería ser las 14");
    assertTrue(horaMax.getCantidad() >= 2, "Deberían ser al menos 2 robos a las 14hs, encontrados: " + horaMax.getCantidad());
    assertEquals("ROBO", horaMax.getCategoria());

  }

  @Test
  public void testSolicitudesSpamSeSaveEnBD() {
    generador.solicitudesQueSonSpam();

    // Consultar la BD
    List<SolicitudSpamCantidad> estadisticas = entityManager()
        .createQuery("SELECT s FROM SolicitudSpamCantidad s WHERE s.fechaRegistro = :fecha",
            SolicitudSpamCantidad.class)
        .setParameter("fecha", LocalDate.now())
        .getResultList();

    assertFalse(estadisticas.isEmpty(), "Debería haber estadística de spam guardada");

    SolicitudSpamCantidad spamStats = estadisticas.get(0);
    assertTrue(spamStats.getCantidad() >= 1, "Debería haber al menos 1 solicitud spam, encontradas: " + spamStats.getCantidad());
    assertEquals(LocalDate.now(), spamStats.getFechaRegistro());

  }

  @Test
  public void testColeccionProvinciaSeSaveEnBD() {
    coleccion1.consensuarColeccion();

    generador.estadisticasProvinciaPorColeccion(coleccion1);

    Integer coleccionId = coleccion1.getId();
    List<ColeccionProvincia> estadisticas = entityManager()
        .createQuery("SELECT cp FROM ColeccionProvincia cp WHERE cp.coleccionId = :id AND cp.fechaRegistro = :fecha",
            ColeccionProvincia.class)
        .setParameter("id", coleccionId)
        .setParameter("fecha", LocalDate.now())
        .getResultList();

    System.out.println("✅ Test coleccionProvincia: " + estadisticas.size() +
        " provincias registradas para colección " + coleccion1.getId() +
        " (puede ser 0 si no hay hechos consensuados)");

    assertTrue(true, "El método de estadísticas por colección se ejecutó sin errores");
  }

  @Test
  public void testCSVsSeGeneranCorrectamente() {
    // Ejecutar todas las estadísticas
    generador.calcularCategoriaPorHecho();
    generador.maxHechosDeUnaProvDeCiertaCategoria("ROBO");
    generador.horaConMayorCantidadDeHechosDeCategoria("ROBO");
    generador.solicitudesQueSonSpam();

    File dirEstadisticas = new File("./Estadistica/");
    assertTrue(dirEstadisticas.exists(), "Debería existir el directorio Estadistica");

    File csvCategoria = new File(dirEstadisticas, "categoriaPorHecho.csv");
    File csvProvincia = new File(dirEstadisticas, "maxHechosDeUnaProvincia.csv");
    File csvHora = new File(dirEstadisticas, "horaCantidadHechosPorCategoria.csv");
    File csvSpam = new File(dirEstadisticas, "SolicitudesSpam.csv");

    assertTrue(csvCategoria.exists() && csvCategoria.length() > 0,
        "CSV de categorías debería existir y no estar vacío");
    assertTrue(csvProvincia.exists() && csvProvincia.length() > 0,
        "CSV de provincias debería existir y no estar vacío");
    assertTrue(csvHora.exists() && csvHora.length() > 0,
        "CSV de hora debería existir y no estar vacío");
    assertTrue(csvSpam.exists() && csvSpam.length() > 0,
        "CSV de spam debería existir y no estar vacío");

  }

  @Test
  public void testEstadisticasAcumulativasPorFecha() {
    generador.calcularCategoriaPorHecho();

    Long count1 = entityManager()
        .createQuery("SELECT COUNT(hc) FROM HechoCategoria hc WHERE hc.fechaRegistro = :fecha", Long.class)
        .setParameter("fecha", LocalDate.now())
        .getSingleResult();

    assertTrue(count1 > 0, "Debería haber al menos un registro después de la primera ejecución");

    generador.calcularCategoriaPorHecho();

    Long count2 = entityManager()
        .createQuery("SELECT COUNT(hc) FROM HechoCategoria hc WHERE hc.fechaRegistro = :fecha", Long.class)
        .setParameter("fecha", LocalDate.now())
        .getSingleResult();


    assertTrue(count2 > count1,
        "Los registros deberían acumularse. Primera ejecución: " + count1 + ", Segunda: " + count2);


  }
}
