package ar.edu.utn.frba.dds.controlador;

import ar.edu.utn.frba.dds.models.Rol;
import ar.edu.utn.frba.dds.repositorios.RepositorioUsuarios;
import io.github.flbulgarelli.jpa.extras.TransactionalOps;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;
import io.javalin.http.Context;
import java.util.HashMap;
import java.util.Map;

public class HomeController implements WithSimplePersistenceUnit, TransactionalOps {
  RepositorioUsuarios repoUsuarios = new RepositorioUsuarios();

  public void index(Context ctx) {
    Map<String, Object> model = SessionController.manejarSession(ctx);

    model.put("personas", repoUsuarios.contar());

    ctx.render("home.html.hbs", model);
  }
}
