package ar.edu.utn.frba.dds.controlador;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.Usuario;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import ar.edu.utn.frba.dds.repositorios.RepositorioUsuarios;
import io.javalin.http.Context;

import java.util.List;
import java.util.Map;

public class UsuariosController {

  RepositorioHechos repoHechos;
  RepositorioUsuarios repoUsuarios;

  public UsuariosController() {
    this.repoHechos = new RepositorioHechos();
    this.repoUsuarios = new RepositorioUsuarios();
  }

  public void show(Context ctx) {

    List<Hecho> hechos;
    Map<String, Object> model = SessionController.manejarSession(ctx);

    Long user_id = ctx.sessionAttribute("user_id");

    Usuario usuario = repoUsuarios.findById(user_id);

    if(ctx.queryParam("filtro_fulltext") != null && !ctx.queryParam("filtro_fulltext").isEmpty()){
      hechos = repoHechos.buscarFulltextUsuario(user_id, ctx.queryParam("filtro_fulltext"));
    } else {
      hechos = repoHechos.buscarHechosUsuario(user_id);
    }

    model.put("hechos", hechos);
    model.put("usuario", usuario);
    model.put("vista_usuario", true);
    model.put("filtro_fulltext", ctx.queryParam("filtro_fulltext"));

    ctx.render("listarHechos.html.hbs", model);
  }
}
