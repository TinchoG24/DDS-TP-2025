package ar.edu.utn.frba.dds.models.estadisticas;

import ar.edu.utn.frba.dds.exceptions.DirectorioInvalidoException;
import ar.edu.utn.frba.dds.exceptions.EstaditicaDataException;
import ar.edu.utn.frba.dds.models.Coleccion;
import ar.edu.utn.frba.dds.repositorios.RepositorioEstadisticas;
import com.opencsv.CSVWriter;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import com.opencsv.exceptions.CsvDataTypeMismatchException;
import com.opencsv.exceptions.CsvRequiredFieldEmptyException;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class GeneradorEstadisticas implements WithSimplePersistenceUnit {

  private final RepositorioEstadisticas repositorioEstadisticas = new RepositorioEstadisticas();

  public void estadisticasProvinciaPorColeccion(Coleccion coleccion) {
    List<ColeccionProvincia> results = repositorioEstadisticas.obtenerProvinciasPorColeccion(coleccion.getId());

    // Guardar cada registro en BD usando el repositorio

    repositorioEstadisticas.guardarTodas(results);
  }

  public void calcularCategoriaPorHecho() {
    List<HechoCategoria> results = repositorioEstadisticas.obtenerEstadisticasPorCategoria();

    // Guardar cada registro en BD usando el repositorio
    repositorioEstadisticas.guardarTodas(results);

    // Exportar a CSV como antes
    imprimirCsv(results, "categoriaPorHecho.csv");
  }

  public void maxHechosDeUnaProvDeCiertaCategoria(String categoria) {
    List<HechoProvincia> results = repositorioEstadisticas.obtenerProvinciaConMasHechosPorCategoria(categoria);

    // Guardar cada registro en BD usando el repositorio
    repositorioEstadisticas.guardarTodas(results);

    // Exportar a CSV como antes
    imprimirCsv(results, "maxHechosDeUnaProvincia.csv");
  }

  public void horaConMayorCantidadDeHechosDeCategoria(String categoria) {
    List<HoraCategoria> results = repositorioEstadisticas.obtenerHoraConMasHechosPorCategoria(categoria);


    // Guardar cada registro en BD usando el repositorio
    repositorioEstadisticas.guardarTodas(results);

    // Exportar a CSV como antes
    imprimirCsv(results, "horaCantidadHechosPorCategoria.csv");
  }

  public void solicitudesQueSonSpam() {

    SolicitudSpamCantidad resultado =  repositorioEstadisticas.contarSolicitudesSpam();;

    List<SolicitudSpamCantidad> results = new ArrayList<>();
    results.add(resultado);

    // Guardar en BD usando el repositorio
    repositorioEstadisticas.guardar(resultado);

    // Exportar a CSV como antes
    imprimirCsv(results, "SolicitudesSpam.csv");
  }

  private <E> void imprimirCsv(List<E> contenido, String fileName) {
    File directorio = new File("./Estadistica/");
    if (!directorio.exists()) {
      if (!directorio.mkdirs()) {
        throw new DirectorioInvalidoException("No se pudo crear directorio Estadistica");
      }
    }

    try (Writer writer = new OutputStreamWriter(
        new FileOutputStream(new File(directorio, fileName)),
        StandardCharsets.UTF_8)) {

      StatefulBeanToCsv<E> beanToCsv = new StatefulBeanToCsvBuilder<E>(writer)
          .withSeparator(';')
          .withQuotechar(CSVWriter.NO_QUOTE_CHARACTER)
          .build();

      beanToCsv.write(contenido);

    } catch (CsvDataTypeMismatchException | CsvRequiredFieldEmptyException e) {
      throw new EstaditicaDataException("Error al escribir datos del CSV");
    } catch (Exception e) {
      throw new RuntimeException("Error generando CSV", e);
    }
  }
}
