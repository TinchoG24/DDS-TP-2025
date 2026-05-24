package ar.edu.utn.frba.dds.controlador;

import ar.edu.utn.frba.dds.exceptions.ForbiddenException;
import ar.edu.utn.frba.dds.models.Rol;
import ar.edu.utn.frba.dds.models.Usuario;
import ar.edu.utn.frba.dds.repositorios.RepositorioUsuarios;
import io.github.flbulgarelli.jpa.extras.TransactionalOps;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;
import io.javalin.http.Context;
import java.util.HashMap;
import java.util.Map;

public class SessionController implements WithSimplePersistenceUnit, TransactionalOps {
  RepositorioUsuarios repoUsuarios = new RepositorioUsuarios();

  public void show(Context context) {
    if (context.sessionAttribute("user_id") != null) {
      context.redirect("/");
    }

    Map<String, Object> modelo = new HashMap<>();
    if ("true".equals(context.queryParam("error"))) {
      modelo.put("error", "usuario o contraseña invalidas");
    }
    context.render("login.html.hbs", modelo);
  }

  public void create(Context context) {
    try {
      var usuario = repoUsuarios.buscar(
          context.formParam("nombre"),
          context.formParam("password")
      );

      // Guardar en sesión
      context.sessionAttribute("user_id", usuario.getId());
      context.sessionAttribute("usuario_nombre", usuario.getNombre());
      context.sessionAttribute("rol", usuario.getRol());

      // Redirigir a inicio
      context.redirect("/");

    } catch (Exception e) {
      e.printStackTrace();

      // Enviar mensaje de error al login
      Map<String, Object> modelo = new HashMap<>();
      modelo.put("error", "Usuario o contraseña incorrectos");
      context.render("login.html.hbs", modelo);
    }
  }

  public void showRegister(Context ctx) {
    if (ctx.sessionAttribute("user_id") != null) {
      ctx.redirect("/");
    }

    Map<String, Object> model = new HashMap<>();
    model.put("personas", repoUsuarios.contar());
    ctx.render("register.html.hbs");
  }

  public void register(Context context) {
    String nombre = context.formParam("nombre");
    String password = context.formParam("password");
    Map<String, Object> model = new HashMap<>();

    withTransaction(() -> {
      if (nombre == null || nombre.isBlank() || password == null || password.isBlank()) {
        model.put("mensaje", "Debe completar los campos.");
      } else if (repoUsuarios.existe(nombre)) {
        model.put("mensaje", "El usuario ya existe.");
      } else {
        repoUsuarios.registrar(new Usuario(nombre, password, Rol.CONTRIBUYENTE));
        model.put("mensaje", "Usuario registrado correctamente.");
      }
      model.put("personas", repoUsuarios.contar());
    });

    model.put("personas", repoUsuarios.contar());
    context.redirect("/");
  }

  public void close(Context ctx) {
    ctx.req().getSession().invalidate();

    ctx.header("HX-Redirect", "/");
    ctx.status(200);
  }

  public static Map<String, Object> manejarSession(Context ctx){
    Map<String, Object> model = new HashMap<>();

    model.put("user_id", ctx.sessionAttribute("user_id"));
    model.put("usuario_nombre", ctx.sessionAttribute("usuario_nombre"));
    model.put("usuario_admin", ctx.sessionAttribute("rol") == Rol.ADMIN);

    return model;
  }

  public static void adminOnly(Context ctx) {
    if(ctx.sessionAttribute("rol") != Rol.ADMIN){
      throw new ForbiddenException("No tiene acceso a esta URL");
    };
  }
}
