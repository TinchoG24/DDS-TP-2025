package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.models.Coleccion;
import ar.edu.utn.frba.dds.models.estadisticas.GeneradorEstadisticas;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDeDatos;
import ar.edu.utn.frba.dds.repositorios.RepositorioColecciones;
import ar.edu.utn.frba.dds.repositorios.RepositorioFuentes;
import ar.edu.utn.frba.dds.repositorios.RepositorioEstadisticas;

import java.util.List;

public class Main {
  public static void main(String[] args) {

    RepositorioColecciones repoColec = new RepositorioColecciones();
    RepositorioFuentes repoFuente = new RepositorioFuentes();
    RepositorioEstadisticas repoEstadisticas = new RepositorioEstadisticas();


    switch (args[0]) {
      case "actualizar_fuentes" -> repoFuente.obtenerTodos().forEach(FuenteDeDatos::actualizar);
      case "consensuar_colecciones" ->
          repoColec.withTransaction(() -> {
            repoColec.obtenerTodos().forEach(Coleccion::consensuarColeccion);
          });
      case "generarEstadisticas" -> {

        GeneradorEstadisticas generador = new GeneradorEstadisticas();

        repoEstadisticas.withTransaction(() -> {

          repoEstadisticas.limpiarTodasLasEstadisticas();

          generador.calcularCategoriaPorHecho();
          generador.solicitudesQueSonSpam();

          // Obtener todas las categorías dinámicamente
          List<String> categorias = repoEstadisticas.obtenerTodasLasCategorias();

          // Generar estadísticas para cada categoría
          for (String categoria : categorias) {
            generador.maxHechosDeUnaProvDeCiertaCategoria(categoria);
            generador.horaConMayorCantidadDeHechosDeCategoria(categoria);
          }

          // Generar estadísticas para todas las colecciones
          List<Coleccion> colecciones = repoColec.obtenerTodos();
          if (!colecciones.isEmpty()) {
            for (Coleccion coleccion : colecciones) {
              generador.estadisticasProvinciaPorColeccion(coleccion);
            }
          }

        });
      }
      default -> throw new RuntimeException("Cantidad de argumentos incorrectos");
    }
  }
}
