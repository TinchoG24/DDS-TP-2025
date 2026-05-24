package ar.edu.utn.frba.dds.controlador;

import ar.edu.utn.frba.dds.models.Rol;
import ar.edu.utn.frba.dds.models.estadisticas.*;
import ar.edu.utn.frba.dds.repositorios.RepositorioEstadisticas;
import ar.edu.utn.frba.dds.repositorios.RepositorioColecciones;
import io.javalin.http.Context;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.opencsv.CSVWriter;

public class EstadisticasController {

  private RepositorioEstadisticas repositorioEstadisticas;
  private RepositorioColecciones repositorioColecciones;

  public EstadisticasController() {
    this.repositorioEstadisticas = new RepositorioEstadisticas();
    this.repositorioColecciones = new RepositorioColecciones();
  }

  public void index(Context ctx) {
    Map<String, Object> model = SessionController.manejarSession(ctx);

    // Obtener todas las estadísticas por tipo
    List<HechoCategoria> hechosCategoria = repositorioEstadisticas.obtenerPorTipo(HechoCategoria.class);
    List<HechoProvincia> hechosProvincia = repositorioEstadisticas.obtenerPorTipo(HechoProvincia.class);
    List<HoraCategoria> horasCategoria = repositorioEstadisticas.obtenerPorTipo(HoraCategoria.class);
    List<SolicitudSpamCantidad> solicitudesSpam = repositorioEstadisticas.obtenerPorTipo(SolicitudSpamCantidad.class);
    List<ColeccionProvincia> coleccionesProvincia = repositorioEstadisticas.obtenerPorTipo(ColeccionProvincia.class);

    model.put("hechosCategoria", hechosCategoria);
    model.put("hechosProvincia", hechosProvincia);
    model.put("horasCategoria", horasCategoria);
    model.put("solicitudesSpam", solicitudesSpam);
    model.put("coleccionesProvincia", coleccionesProvincia);

    ctx.render("estadisticas.html.hbs", model);
  }

  public void exportarHechosCategoriaCSV(Context ctx) {
    exportarCSV(ctx, HechoCategoria.class, "hechos_por_categoria.csv");
  }

  public void exportarHechosProvinciaCSV(Context ctx) {
    exportarCSV(ctx, HechoProvincia.class, "hechos_por_provincia.csv");
  }

  public void exportarHorasCategoriaCSV(Context ctx) {
    exportarCSV(ctx, HoraCategoria.class, "horas_por_categoria.csv");
  }

  public void exportarSolicitudesSpamCSV(Context ctx) {
    exportarCSV(ctx, SolicitudSpamCantidad.class, "solicitudes_spam.csv");
  }

  public void exportarColeccionesProvinciaCSV(Context ctx) {
    exportarCSV(ctx, ColeccionProvincia.class, "colecciones_por_provincia.csv");
  }

  public void generarEstadisticasPrueba(Context ctx) {
    try {
      GeneradorEstadisticas generador = new GeneradorEstadisticas();

      repositorioEstadisticas.withTransaction(() -> {
        repositorioEstadisticas.limpiarTodasLasEstadisticas();

        generador.calcularCategoriaPorHecho();
        generador.solicitudesQueSonSpam();

        List<String> categorias = repositorioEstadisticas.obtenerTodasLasCategorias();

        for (String categoria : categorias) {
          generador.maxHechosDeUnaProvDeCiertaCategoria(categoria);
          generador.horaConMayorCantidadDeHechosDeCategoria(categoria);
        }

        List<ar.edu.utn.frba.dds.models.Coleccion> colecciones = repositorioColecciones.obtenerTodos();
        if (!colecciones.isEmpty()) {
          for (ar.edu.utn.frba.dds.models.Coleccion coleccion : colecciones) {
            generador.estadisticasProvinciaPorColeccion(coleccion);
          }
        }
      });

      ctx.status(200).result("✅ Estadísticas regeneradas exitosamente para todas las categorías y colecciones. Recarga la página de estadísticas para verlas.");
    } catch (Exception e) {
      ctx.status(500).result("❌ Error al generar estadísticas: " + e.getMessage() +
          "\n\nAsegúrate de tener datos de hechos en la base de datos.");
    }
  }

  private <T extends Estadistica> void exportarCSV(Context ctx, Class<T> tipo, String nombreArchivo) {
    try {
      List<T> estadisticas = repositorioEstadisticas.obtenerPorTipo(tipo);

      if (estadisticas.isEmpty()) {
        ctx.status(404).result("No hay datos disponibles para exportar");
        return;
      }

      StringWriter stringWriter = new StringWriter();
      CSVWriter csvWriter = new CSVWriter(stringWriter);

      // Escribir headers
      csvWriter.writeNext(estadisticas.get(0).getCsvHeaders());

      // Escribir datos
      for (T estadistica : estadisticas) {
        csvWriter.writeNext(estadistica.toCsvRow());
      }

      csvWriter.close();

      // Configurar respuesta
      ctx.contentType("text/csv");
      ctx.header("Content-Disposition", "attachment; filename=\"" + nombreArchivo + "\"");
      ctx.result(stringWriter.toString());

    } catch (Exception e) {
      ctx.status(500).result("Error al generar el CSV: " + e.getMessage());
    }
  }
}
