package ar.edu.utn.frba.dds.controlador;

import ar.edu.utn.frba.dds.adapters.AdapterGeodecode;
import ar.edu.utn.frba.dds.adapters.AdapterNominatim;
import ar.edu.utn.frba.dds.models.Coleccion;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.Rol;
import ar.edu.utn.frba.dds.models.algoritmos.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.models.filtros.*;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDeDatos;
import ar.edu.utn.frba.dds.repositorios.RepositorioColecciones;
import ar.edu.utn.frba.dds.repositorios.RepositorioFuentes;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;
import io.javalin.http.Context;

import java.time.LocalDateTime;
import java.util.*;

public class ColeccionesController implements WithSimplePersistenceUnit {
  RepositorioColecciones repoColecciones= new RepositorioColecciones();;
  RepositorioFuentes repoFuentes = new RepositorioFuentes();;
  RepositorioHechos repoHechos = new RepositorioHechos();
  AdapterGeodecode geodecode = new AdapterNominatim();

  public void show(Context ctx) {
    Map<String, Object> model = SessionController.manejarSession(ctx);

    model.put("colecciones", repoColecciones.obtenerTodos());

    ctx.render("colecciones.html.hbs", model);
  }

  public void showNavegar(Context ctx) {
    Map<String, Object> model = SessionController.manejarSession(ctx);
    try {

      Coleccion coleccion = repoColecciones.buscarPorId(Integer.parseInt(ctx.pathParam("id")));

      List<Filtro> filtros;

      List<Hecho> hechos;

      String fulltext = ctx.queryParam("filtro_fulltext");

      boolean consensuado = ctx.queryParam("es_consensuado") != null;

      model.put("coleccion", coleccion);

      if (fulltext != null && !Objects.equals(fulltext, "")) {
        hechos = repoHechos.buscarFulltextEnColeccion(fulltext, coleccion);
      } else {
        filtros = this.prepararFiltros(ctx);
        hechos = coleccion.navegarConFiltros(filtros, consensuado);
      }
      model.put("hechos", hechos);
    } catch(RuntimeException e) {
      model.put("hechos", new ArrayList<Hecho>());
    }

    ctx.render("navegarColeccion.html.hbs", model);
  }

  public void showCreate(Context ctx) {
    Map<String, Object> model = SessionController.manejarSession(ctx);

    List<FuenteDeDatos> fuentes = repoFuentes.obtenerTodos();

    model.put("fuentes", fuentes);

    ctx.render("crearColeccion.html.hbs",model);
  }

  public void create(Context ctx) {
    AlgoritmoConsenso algoritmo = AlgoritmoConsenso.fromString(ctx.formParam("algoritmo"));
    Integer idFuente = Integer.parseInt(ctx.formParam("fuente"));

    FuenteDeDatos fuente = this.repoFuentes.buscarPorId(idFuente);

    withTransaction(() -> {
      String titulo = ctx.formParam("titulo");
      String descripcion = ctx.formParam("descripcion");
      String categoria = ctx.formParam("categoria");

      Coleccion coleccion = new Coleccion(fuente, titulo, descripcion, categoria, algoritmo);

      this.repoColecciones.guardar(coleccion);
    });

    ctx.redirect("/colecciones");
  }

  public void showConfigurar(Context ctx) {
    SessionController.adminOnly(ctx);
    Map<String, Object> model = SessionController.manejarSession(ctx);

    Coleccion coleccion = this.repoColecciones.buscarPorId(Integer.parseInt(ctx.pathParam("id")));

    String algoritmo = coleccion.getAlgoritmo() == null ? "" : coleccion.getAlgoritmo().toString();

    model.put("coleccion", coleccion);
    model.put("selectedAlgoritmoNinguno", algoritmo.isEmpty() ? "selected" : "");
    model.put("selectedAlgoritmoABSOLUTO", "ABSOLUTO".equals(algoritmo) ? "selected" : "");
    model.put("selectedAlgoritmoMayoria", "MAYORIA_SIMPLE".equals(algoritmo) ? "selected" : "");
    model.put("selectedAlgoritmoMultiples", "MULTIPLES_MENCIONES".equals(algoritmo) ? "selected" : "");

    ctx.render("configurarColeccion.html.hbs", model);
  }

  public void update(Context ctx) {
    SessionController.adminOnly(ctx);
    Integer idColeccion = Integer.parseInt(ctx.pathParam("id"));

    String titulo = ctx.formParam("titulo");
    String descripcion = ctx.formParam("descripcion");
    String categoria = ctx.formParam("categoria");
    AlgoritmoConsenso algoritmo = AlgoritmoConsenso.fromString(ctx.formParam("algoritmo"));

    Coleccion coleccion = this.repoColecciones.buscarPorId(idColeccion);

    coleccion.setTitulo(titulo);
    coleccion.setDescripcion(descripcion);
    coleccion.setCategoria(categoria);
    coleccion.setAlgoritmo(algoritmo);

    withTransaction(() -> {
      this.repoColecciones.update(coleccion);
    });

    ctx.header("HX-Redirect", "/colecciones");
  }

  private List<Filtro> prepararFiltros(Context ctx){

    List<Filtro> filtros = new ArrayList<>();
    // Implementar Logica de filtros

    if (tieneFiltro(ctx.queryParam("filtro_titulo"))) {
      filtros.add(new FiltroTitulo(ctx.queryParam("filtro_titulo")));
    }
    if (tieneFiltro(ctx.queryParam("filtro_lugar"))){
      System.out.println("Entre a filtroLugar");
      Map<String, String> direccionEnPartes = this.dividirDireccion(ctx.queryParam("filtro_lugar"));
      System.out.println(direccionEnPartes);
      Map<String, Double> latlon = this.geodecode.obtenerLatLon(direccionEnPartes.get("direccion"),
          direccionEnPartes.get("localidad"), direccionEnPartes.get("provincia"));

      System.out.println("Latitud: " + latlon.get("latitud") + " " + "Longitud: " + latlon.get("longitud"));

      filtros.add(new FiltroLugar(latlon.get("latitud"), latlon.get("longitud")));
    }
    if (tieneFiltro(ctx.queryParam("filtro_ocurrencia_desde"))
        && tieneFiltro(ctx.queryParam("filtro_ocurrencia_hasta"))) {
      filtros.add(new FiltroFechaHecho(
          LocalDateTime.parse(ctx.queryParam("filtro_ocurrencia_desde")),
          LocalDateTime.parse(ctx.queryParam("filtro_ocurrencia_hasta"))));

    }
    if (tieneFiltro(ctx.queryParam("filtro_carga_desde"))
        && tieneFiltro(ctx.queryParam("filtro_carga_hasta"))) {
      filtros.add(new FiltroFechaHecho(
          LocalDateTime.parse(ctx.queryParam("filtro_carga_desde")),
          LocalDateTime.parse(ctx.queryParam("filtro_carga_hasta"))));
    }

    return filtros;
  }

  private boolean tieneFiltro(String filtro) {
    return filtro != null && !Objects.equals(filtro, "");
  }

  public Map<String, String> dividirDireccion(String texto) {
    Map<String, String> partes = new HashMap<>();

    if (texto == null || texto.isBlank()) {
      return partes;
    }

    String[] secciones = texto.split(",");

    // Eliminar espacios en blanco en cada parte
    for (int i = 0; i < secciones.length; i++) {
      secciones[i] = secciones[i].trim();
    }

    if (secciones.length >= 1) partes.put("direccion", secciones[0]);
    if (secciones.length >= 2) partes.put("localidad", secciones[1]);
    if (secciones.length >= 3) partes.put("provincia", secciones[2]);

    return partes;
  }

}
