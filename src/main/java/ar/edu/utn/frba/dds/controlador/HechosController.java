package ar.edu.utn.frba.dds.controlador;

import ar.edu.utn.frba.dds.adapters.AdapterGeodecode;
import ar.edu.utn.frba.dds.adapters.AdapterImagenes;
import ar.edu.utn.frba.dds.exceptions.ForbiddenException;
import ar.edu.utn.frba.dds.exceptions.NoPuedeEditarException;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.Rol;
import ar.edu.utn.frba.dds.models.Usuario;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDeDatos;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDinamica;
import ar.edu.utn.frba.dds.repositorios.RepositorioFuentes;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import ar.edu.utn.frba.dds.repositorios.RepositorioUsuarios;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;
import io.javalin.http.Context;
import io.javalin.http.UploadedFile;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class HechosController implements WithSimplePersistenceUnit {
  RepositorioHechos repoHechos = new RepositorioHechos();
  AdapterGeodecode geodecode;
  AdapterImagenes imgAdapter;

  RepositorioFuentes repoFuentes;
  RepositorioUsuarios repoUsuarios;

  public HechosController(AdapterGeodecode geodecode, AdapterImagenes imagenes) {
    this.geodecode = geodecode;
    this.imgAdapter = imagenes;
    this.repoFuentes = new RepositorioFuentes();
    this.repoUsuarios = new RepositorioUsuarios();
  }

  public void create(Context ctx) {

    String titulo = ctx.formParam("titulo");
    String descripcion = ctx.formParam("descripcion");
    String categoria = ctx.formParam("categoria");
    String fechaOcurrencia = ctx.formParam("fechaDeOcurrencia");
    String direccion = ctx.formParam("direccion");
    String localidad = ctx.formParam("localidad");
    String provincia = ctx.formParam("provincia");
    String tipoLugar = ctx.formParam("tipoLugar");
    int idFuente = Integer.parseInt(ctx.formParam("id_fuente"));

    //TODO: Aca hay que ver como se guarda el contenido multimedia. Se podria guardar
    //TODO: validar si mando archivo multimedia o no.

    Map<String, Double> latlon = this.geodecode.obtenerLatLon(direccion, localidad, provincia);

    LocalDateTime fecha = LocalDateTime.parse(fechaOcurrencia);

    Hecho hecho = new Hecho(titulo, provincia, tipoLugar, descripcion,
        categoria, latlon.get("latitud"), latlon.get("longitud"), fecha, null);

    guardarMultimedia(ctx.uploadedFiles("imagenes"),
        ctx.uploadedFiles("videos"),
        hecho);

    withTransaction(() -> {
      FuenteDeDatos fuente = repoFuentes.buscarPorId(idFuente);

      FuenteDinamica fuenteD = (FuenteDinamica) fuente;

      if (ctx.sessionAttribute("user_id") != null) {
        Usuario usuario = this.repoUsuarios.findById(ctx.sessionAttribute("user_id"));
        fuenteD.subirHechoRegistrado(hecho, usuario);
      } else {
        fuenteD.subirHechoAnonimo(hecho);
      }
    });

    ctx.redirect("/");
  }

  public void show(Context ctx) {
    Map<String, Object> model = SessionController.manejarSession(ctx);

    List<Hecho> hechos = repoHechos.obtenerTodos();

    model.put("hechos", hechos);

    ctx.render("hechos.html.hbs", model);
  }

  public void showCreate(Context ctx) {
    Map<String, Object> model = SessionController.manejarSession(ctx);

    List<FuenteDeDatos> fuentesDinamicas = repoFuentes.obtenerDeTipo(FuenteDinamica.class);
    model.put("fuentes", fuentesDinamicas);

    ctx.render("crearHecho.html.hbs", model);
  }

  public void showOne(Context ctx) {
    Map<String, Object> model = SessionController.manejarSession(ctx);

    int id = Integer.parseInt(ctx.pathParam("id"));
    var hecho = repoHechos.buscarPorid(id);

    // Obtener la dirección a partir de las coordenadas
    String direccion = geodecode.obtenerDireccion(hecho.getLatitud(), hecho.getLongitud());
    model.put("direccion", direccion);

    model.put("hecho", hecho);

    ctx.render("hecho.html.hbs", model);
  }

  public void update(Context ctx) {
    Map<String, Object> model = SessionController.manejarSession(ctx);

    int id = Integer.parseInt(ctx.pathParam("id"));

    Hecho hecho = repoHechos.buscarPorid(id);

    Usuario usuario = this.repoUsuarios.findById(ctx.sessionAttribute("user_id"));

    if (!hecho.puedeEditar(usuario)) {
      throw new NoPuedeEditarException("No se puede editar el hecho porque el usuario no coincide o es anonimo");
    }

    withTransaction(() -> {
      hecho.setTitulo(ctx.formParam("titulo"));
      hecho.setCategoria(ctx.formParam("categoria"));
      hecho.setDescripcion(ctx.formParam("descripcion"));
      hecho.setTipoLugar(ctx.formParam("tipoLugar"));

      repoHechos.update(hecho);
    });

    ctx.header("HX-Redirect", "/hechos");
  }

  public void showEdit(Context ctx) {
    Map<String, Object> model = SessionController.manejarSession(ctx);

    int id = Integer.parseInt(ctx.pathParam("id"));
    var hecho = repoHechos.buscarPorid(id);

    model.put("hecho", hecho);

    ctx.render("editarHecho.html.hbs", model);
  }

  private void guardarMultimedia(List<UploadedFile> imgs, List<UploadedFile> vids, Hecho hecho) {

    for (UploadedFile img : imgs) {
      if(img != null && img.size() > 0) {
        System.out.println("Se proceso una imagen");
        String url = this.imgAdapter.subirContenido(img);
        hecho.agregarImagen(url);
      }
    }

    for (UploadedFile vid : vids) {
      if(vid != null && vid.size() > 0) {
        System.out.println("Se proceso un video");
        String url = this.imgAdapter.subirContenido(vid);
        hecho.agregarVideo(url);
      }
    }
  }
}
