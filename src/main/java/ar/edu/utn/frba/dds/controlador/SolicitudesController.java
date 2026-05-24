package ar.edu.utn.frba.dds.controlador;

import ar.edu.utn.frba.dds.models.SolicitudEliminacion;
import ar.edu.utn.frba.dds.models.detectordespam.DetectorBasicoDeSpam;
import ar.edu.utn.frba.dds.models.detectordespam.DetectorDeSpam;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import ar.edu.utn.frba.dds.repositorios.RepositorioSolicitudes;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;
import io.javalin.http.Context;
import java.util.List;
import java.util.Map;

public class SolicitudesController implements WithSimplePersistenceUnit   {
  RepositorioSolicitudes repoSoli = new RepositorioSolicitudes();
  RepositorioHechos repoHechos = new RepositorioHechos();
  DetectorDeSpam detector = new DetectorBasicoDeSpam();

  public void index(Context ctx) {

    SessionController.adminOnly(ctx);
    Map<String, Object> model = SessionController.manejarSession(ctx);

    List<SolicitudEliminacion> solicitudes = repoSoli.obtenerTodos();
    model.put("solicitudes", solicitudes);

    ctx.render("solicitudes.html.hbs", model);
  }


  public void showCreate(Context ctx) {
    Map<String, Object> model = SessionController.manejarSession(ctx);

    int idHecho = Integer.parseInt(ctx.pathParam("id"));
    var hecho = repoHechos.buscarPorid(idHecho);

    model.put("hecho", hecho);

    ctx.render("crearSolicitud.html.hbs", model);
  }

  public void create(Context ctx) {

    String motivo = ctx.formParam("motivo");
    int idHecho = Integer.parseInt(ctx.formParam("hecho"));
    var hechoSeleccionado = repoHechos.buscarPorid(idHecho);

    if (motivo == null || motivo.trim().isEmpty()) {
      ctx.html("<div class='alert alert-danger alert-dismissible fade show' role='alert'>" +
          "<strong>Error:</strong> Debe proporcionar un motivo para la solicitud." +
          "<button type='button' class='btn-close' data-bs-dismiss='alert'></button>" +
          "</div>");

      return;
    }

    SolicitudEliminacion solicitudEliminacion = new SolicitudEliminacion(hechoSeleccionado, motivo);

    withTransaction(() -> {
        repoSoli.guardar(solicitudEliminacion, detector);
    });

    ctx.html("<div class='alert alert-success alert-dismissible fade show' role='alert'>" +
        "<strong>¡Éxito!</strong> Su solicitud de eliminación ha sido enviada exitosamente." +
        "<button type='button' class='btn-close' data-bs-dismiss='alert'></button>" +
        "</div>");

  }

  public void updateEstado (Context ctx){
    SessionController.adminOnly(ctx);

    RepositorioSolicitudes repoSolicitudes = new RepositorioSolicitudes();

    String estado = ctx.formParam("estado");
    SolicitudEliminacion solicitudEliminacion = repoSolicitudes.buscarPorId(Integer.parseInt(ctx.pathParam("id")));

    if (estado.equals("ACEPTADA")) {
      this.accept(solicitudEliminacion);
    } else {
      this.reject(solicitudEliminacion);
    }

    // Recargar la solicitud actualizada desde la base de datos
    solicitudEliminacion = repoSolicitudes.buscarPorId(solicitudEliminacion.getId());

    // Crear el modelo para el template
    Map<String, Object> model = Map.of("solicitud", solicitudEliminacion);

    // Renderizar solo la tarjeta actualizada
    ctx.render("solicitudCardWrapper.html.hbs", model);
  }

  private void accept  (SolicitudEliminacion solicitudEliminacion){
    withTransaction(() -> {
      solicitudEliminacion.aceptarSolicitud();
      repoSoli.guardar(solicitudEliminacion, detector);
      // Guardar el hecho con su nuevo estado ELIMINADO
      repoHechos.actualizar(solicitudEliminacion.getHecho());
    });
  }

  private void reject (SolicitudEliminacion solicitudEliminacion){

    withTransaction(() -> {
      solicitudEliminacion.rechazarSolicitud();
      repoSoli.guardar(solicitudEliminacion, detector);
    });
  }
}
