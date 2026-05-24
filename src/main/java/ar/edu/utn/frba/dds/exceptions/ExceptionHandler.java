package ar.edu.utn.frba.dds.exceptions;

import ar.edu.utn.frba.dds.controlador.SessionController;
import io.javalin.http.Context;
import org.hsqldb.Session;

import java.util.HashMap;
import java.util.Map;

public class ExceptionHandler {

  public static void parse(Context ctx, RuntimeException e) {
    Map<String, Object> model = SessionController.manejarSession(ctx);
    String mensaje;
    int code;

    if (e instanceof ColeccionNoEncontradaException
        || e instanceof HechoNoEncontradoException
        || e instanceof FuenteInvalidaException) {
      code = 404;
    } else if (e instanceof CreacionColeccionInvalidaException) {
      code = 400;
    } else if (e instanceof NoPuedeEditarException
        || e instanceof ForbiddenException) {
      code = 403;
    } else {
      code = 500;
      System.out.println("\u001B[31m=====================");
      System.out.println("ERR: " + e.getMessage());
      System.out.println("=====================\u001B[0m");
    }

    mensaje = code == 500 ? "Algo salio mal..." : e.getMessage();

    model.put("code", code);
    model.put("message", mensaje);
    ctx.status(code);
    ctx.render("error.html.hbs", model);
  }
}
