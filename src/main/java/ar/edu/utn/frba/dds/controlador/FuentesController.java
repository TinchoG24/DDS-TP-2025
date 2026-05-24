package ar.edu.utn.frba.dds.controlador;

import ar.edu.utn.frba.dds.exceptions.DirectorioInvalidoException;
import ar.edu.utn.frba.dds.exceptions.FuenteInvalidaException;
import ar.edu.utn.frba.dds.models.Rol;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDeDatos;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDinamica;
import ar.edu.utn.frba.dds.models.fuentes.FuenteEstatica;
import ar.edu.utn.frba.dds.models.fuentes.FuenteMetamapaProxy;
import ar.edu.utn.frba.dds.models.lecturacsv.FactoryDesastresNaturales;
import ar.edu.utn.frba.dds.models.lecturacsv.FactoryIncendios;
import ar.edu.utn.frba.dds.models.lecturacsv.FactoryViales;
import ar.edu.utn.frba.dds.models.lecturacsv.LectorCsv;
import ar.edu.utn.frba.dds.repositorios.RepositorioFuentes;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;
import io.javalin.http.Context;
import io.javalin.http.UploadedFile;
import org.hsqldb.Session;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.HashMap;
import java.util.Objects;

public class FuentesController implements WithSimplePersistenceUnit {
  RepositorioFuentes repoFuentes = new RepositorioFuentes();;

  public void show(Context ctx) {
    SessionController.adminOnly(ctx);
    Map<String, Object> model = SessionController.manejarSession(ctx);

    model.put("fuentes", repoFuentes.obtenerTodos());
    ctx.render("fuentes.html.hbs", model);
  }

  public void showCreate(Context ctx) {
    SessionController.adminOnly(ctx);
    Map<String, Object> model = SessionController.manejarSession(ctx);

    ctx.render("crearFuente.html.hbs", model);
  }

  public void create(Context ctx) {
    String titulo = ctx.formParam("titulo_fuente");

    switch (ctx.formParam("tipoFuente")) {
      case "DINAMICA":
        this.createDinamica(titulo);
        break;
      case "ESTATICA":
        UploadedFile file = ctx.uploadedFile("file");
        String ruta = "./src/main/java/ar/edu/utn/frba/dds/csvs/original/";

        if (file != null) {
          try {
            Files.createDirectories(Paths.get(ruta));


            Path destino = Paths.get(ruta + file.filename());

            InputStream input = file.content();
            Files.copy(input, destino, StandardCopyOption.REPLACE_EXISTING);

          } catch (IOException e) {
            throw new DirectorioInvalidoException("Error al procesar el archivo");
          }
        }

        createEstatica(ctx.formParam("tipoEstatica"), ruta + file.filename(), titulo);
        break;
      case "PROXY":
        createWithURL(ctx.formParam("urlProxy"), titulo);
        break;
      default:
        throw new FuenteInvalidaException("Tipo de fuente no valido");
    }
    ctx.redirect("/fuentes");
  };

  public void showConfigurar(Context ctx) {
    Map<String, Object> modelo = SessionController.manejarSession(ctx);
    SessionController.adminOnly(ctx);

    Integer idFuente = Integer.parseInt(ctx.pathParam("id"));
    FuenteDeDatos fuente = repoFuentes.buscarPorId(idFuente);
    String tipo = repoFuentes.obtenerTipoPorId(idFuente);

    modelo.put("fuente", fuente);
    modelo.put("tipo", tipo);

    ctx.render("configurarFuente.html.hbs", modelo);

  }

  public void update(Context ctx) {
    Integer idFuente = Integer.parseInt(ctx.pathParam("id"));
    String titulo = ctx.formParam("titulo_fuente");

    // Traemos la fuente y su tipo real
    String tipo = repoFuentes.obtenerTipoPorId(idFuente);

    FuenteDeDatos fuente;

    // Traemos la fuente según el tipo real
    if (Objects.equals(tipo, "FuenteDinamica")) {
      fuente = repoFuentes.obtenerFuentePorTipoYId(FuenteDinamica.class, idFuente);
      fuente.setTitulo(titulo);

    } else if (Objects.equals(tipo, "FuenteEstatica")) {
      fuente = repoFuentes.obtenerFuentePorTipoYId(FuenteEstatica.class, idFuente);
      fuente.setTitulo(titulo);

      if (ctx.uploadedFile("file") != null) {
//        String nuevaRuta = guardarArchivo(ctx.uploadedFile("file"));
//        ((FuenteEstatica) fuente).setRutaArchivo(nuevaRuta);
      }

    } else if (Objects.equals(tipo, "FuenteMetamapaProxy")) {
      fuente = repoFuentes.obtenerFuentePorTipoYId(FuenteMetamapaProxy.class, idFuente);
      fuente.setTitulo(titulo);
      ((FuenteMetamapaProxy) fuente).setUrl(ctx.formParam("baseUrl"));

    } else {
      throw new RuntimeException("Tipo de fuente desconocido: " + tipo);
    }

    // Guardamos dentro de transacción
    withTransaction(() -> repoFuentes.update(fuente));

    ctx.redirect("/fuentes");
  }


  private void createDinamica(String titulo){
    FuenteDeDatos fuente = new FuenteDinamica(titulo);

    withTransaction(()->{
      repoFuentes.guardar(fuente);
    });
  }

  private void createWithURL(String url, String titulo){
    FuenteMetamapaProxy fuente = new FuenteMetamapaProxy();
    fuente.setUrl(url);
    fuente.setTitulo(titulo);

    withTransaction(()->{
      repoFuentes.guardar(fuente);
    });
  }

  private void createEstatica(String tipo, String file, String titulo){
    RepositorioHechos repoHechos = new RepositorioHechos();
    String directorio = "./src/main/java/ar/edu/utn/frba/dds/csvs/formatted/";
    LectorCsv lector;

    FuenteDeDatos fuente = switch (tipo) {
      case "VIALES" -> {
        lector = new LectorCsv(new FactoryViales(), file);
        lector.setDirectorio(directorio);
        yield new FuenteEstatica(lector, titulo);
      }
      case "INCENDIOS" -> {
        lector = new LectorCsv(new FactoryIncendios(), file);
        lector.setDirectorio(directorio);
        yield new FuenteEstatica(lector, titulo);
      }
      case "DESASTRES-NATURALES" -> {
        lector = new LectorCsv(new FactoryDesastresNaturales(), file);
        lector.setDirectorio(directorio);
       yield new FuenteEstatica(lector, titulo);
      }
      default -> throw new FuenteInvalidaException("Tipo de fuente no valido");
    };

    withTransaction(() -> {
      repoHechos.guardarMuchos(fuente.obtenerHechos());
      repoFuentes.guardar(fuente);
    });
  }
}
