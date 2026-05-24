package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.models.Coleccion;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.fuentes.FuenteAgregadora;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDeDatos;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDinamica;
import ar.edu.utn.frba.dds.models.fuentes.FuenteEstatica;
import ar.edu.utn.frba.dds.repositorios.RepositorioFuentes;
import ar.edu.utn.frba.dds.repositorios.RepositorioSolicitudes;
import ar.edu.utn.frba.dds.models.lecturacsv.FactoryViales;
import ar.edu.utn.frba.dds.models.lecturacsv.LectorCsv;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class ServicioAgregacionTest {
  RepositorioFuentes contexto;
  @BeforeEach
  public void init() {

    contexto = new RepositorioFuentes();
  }



  @Test
  @DisplayName("Crear una coleccion de Fuente de servicio de Agregacion no tira excepcion")
  public void CrearColeccionDelServicioDeAgregacion() {
    ArrayList<FuenteDeDatos> fuentes = new ArrayList<>();

    String rutaArchivo = "./src/test/java/ar/edu/utn/frba/dds/csvFiles/antes/VialesTest.csv";
    LectorCsv lector = new LectorCsv(new FactoryViales(), rutaArchivo);
    lector.setDirectorio("./src/test/java/ar/edu/utn/frba/dds/csvFiles/finales/");

    FuenteEstatica fuenteEstatica = new FuenteEstatica(lector, null);

    FuenteDinamica fuenteDinamica = new FuenteDinamica();

    fuentes.add(fuenteEstatica);
    fuentes.add(fuenteDinamica);

    assertDoesNotThrow(() -> new Coleccion(new FuenteAgregadora(fuentes, null),"asda","asda","dasda"));

  }

  @Test
  @DisplayName("Recorrer una lista de hechos no tira excepcion")
  public void SePuedeRecorrerHechos() {
    Hecho hecho = new Hecho("Hecho de prueba", "Provincia", "tipoLugar","Colision vehiculo-vehiculo",
        "Colisiones", 25.45, 55.65, LocalDateTime.now(), null);

    FuenteDinamica fuenteDinamica = new FuenteDinamica();
    fuenteDinamica.subirHechoAnonimo(hecho);

    ArrayList<FuenteDeDatos> fuentes = new ArrayList<>();
    fuentes.add(fuenteDinamica);
    Coleccion colec = new Coleccion(new FuenteAgregadora(fuentes, null),"asda","asda","dasda");
    assertDoesNotThrow(() -> colec.navegar(false));
  }

  @Test
  @DisplayName("Actualizar hechos de un servicio de agregacion")
  public void ActualizarHechosDeUnServicioDeAgregacion() {
    ArrayList<FuenteDeDatos> fuentes = new ArrayList<>();

    FuenteDinamica fuenteDinamica = new FuenteDinamica();

    FuenteDinamica fuenteDinamica2 = new FuenteDinamica();

    Hecho hecho1 = new Hecho("Titulo1", "Provincia1", "tipoLugar1", "Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho2 = new Hecho("Titulo2", "Provincia2", "tipoLugar2", "Descripcion2", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho3 = new Hecho("Titulo3", "Provincia3", "tipoLugar3", "Descripcion3", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho4 = new Hecho("Titulo4", "Provincia4", "tipoLugar4", "Descripcion4", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);

    fuenteDinamica.subirHechoAnonimo(hecho1);
    fuenteDinamica.subirHechoAnonimo(hecho2);
    fuenteDinamica.subirHechoAnonimo(hecho3);

    fuenteDinamica2.subirHechoAnonimo(hecho4);

    fuentes.add(fuenteDinamica);
    fuentes.add(fuenteDinamica2);

    FuenteAgregadora fuenteDeAgregacion = new FuenteAgregadora(fuentes, null);

    Coleccion coleccion = new Coleccion(fuenteDeAgregacion, "Titulo Prueba", "Descripcion prueba", "Categoria");

    RepositorioSolicitudes contexto = new RepositorioSolicitudes();

    assertEquals(4, coleccion.navegar(false).size());

    Hecho hecho5 = new Hecho("Titulo4", "Provincia4", "tipoLugar4","Descripcion4", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);

    fuenteDinamica2.subirHechoAnonimo(hecho5);

    fuenteDeAgregacion.actualizar();

    assertEquals(5, coleccion.navegar(false).size());
  }
}
