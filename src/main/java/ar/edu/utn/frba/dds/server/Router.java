package ar.edu.utn.frba.dds.server;

import ar.edu.utn.frba.dds.adapters.AdapterCloudinary;
import ar.edu.utn.frba.dds.adapters.AdapterImgBB;
import ar.edu.utn.frba.dds.adapters.AdapterNominatim;
import ar.edu.utn.frba.dds.controlador.*;
import ar.edu.utn.frba.dds.exceptions.ExceptionHandler;
import io.github.flbulgarelli.jpa.extras.test.SimplePersistenceTest;
import io.javalin.Javalin;

public class Router implements SimplePersistenceTest {
  public void configure(Javalin app) {
    HomeController home = new HomeController();
    SessionController session = new SessionController();
    HechosController hechosController = new HechosController(new AdapterNominatim(), new AdapterCloudinary());
    SolicitudesController solicitudesController = new SolicitudesController();
    ColeccionesController coleccionesController = new ColeccionesController();
    FuentesController fuentesController = new FuentesController();
    EstadisticasController estadisticasController = new EstadisticasController();
    UsuariosController usuariosController = new UsuariosController();

    app.before(ctx -> {
      String path = ctx.path();
      boolean enRutaLimitada = path.equals("/solicitudes")
          || path.equals("/fuentes") || path.equals("/estadisticas")
          || path.equals("/fuentes/nueva") || path.equals("/colecciones/nueva");

      if (enRutaLimitada && ctx.sessionAttribute("user_id") == null) {
        ctx.redirect("/login");
      }
    });

    app.get("/", home::index);
    app.get("/register", session::showRegister);
    app.post("/register", session::register);
    app.get("/login", session::show);
    app.post("/login", session::create);
    app.delete("/login", session::close);

    app.get("/usuarios/{id}/hechos", usuariosController::show);

    app.get("/hechos", hechosController::show);
    app.get("/hechos/nuevo", hechosController::showCreate);
    app.post("/hechos", hechosController::create);
    app.get("/hechos/{id}", hechosController::showOne);
    app.get("/hechos/edicion/{id}", hechosController::showEdit);
    app.put("/hechos/{id}", hechosController::update);

    app.get("/solicitudes", solicitudesController::index);
    app.get("/solicitudes/nueva/{id}", solicitudesController::showCreate);
    app.post("/solicitudes/guardar", solicitudesController::create);
    app.patch("/solicitudes/{id}", solicitudesController::updateEstado);

    app.get("/colecciones", coleccionesController::show);
    app.get("/colecciones/{id}/hechos", coleccionesController::showNavegar);
    app.get("/colecciones/nueva", coleccionesController::showCreate);
    app.get("/colecciones/{id}/configuracion", coleccionesController::showConfigurar);
    app.post("/colecciones", coleccionesController::create);
    app.put("/colecciones/{id}", coleccionesController::update);

    app.get("/fuentes", fuentesController::show);
    app.get("/fuentes/nueva", fuentesController::showCreate);
    app.post("/fuentes", fuentesController::create);
    app.post("/fuentes/{id}/guardar", fuentesController::update);
    app.get("/fuentes/{id}/configuracion", fuentesController::showConfigurar);

    app.get("/estadisticas", estadisticasController::index);
    app.post("/estadisticas/generar-prueba", estadisticasController::generarEstadisticasPrueba);
    app.get("/estadisticas/export/hechos-categoria", estadisticasController::exportarHechosCategoriaCSV);
    app.get("/estadisticas/export/hechos-provincia", estadisticasController::exportarHechosProvinciaCSV);
    app.get("/estadisticas/export/horas-categoria", estadisticasController::exportarHorasCategoriaCSV);
    app.get("/estadisticas/export/solicitudes-spam", estadisticasController::exportarSolicitudesSpamCSV);
    app.get("/estadisticas/export/colecciones-provincia", estadisticasController::exportarColeccionesProvinciaCSV);


    app.exception(RuntimeException.class, (e, ctx) -> {
      ExceptionHandler.parse(ctx, e);
    });

    app.after(ctx -> {
      entityManager().clear();
    });
  }
}