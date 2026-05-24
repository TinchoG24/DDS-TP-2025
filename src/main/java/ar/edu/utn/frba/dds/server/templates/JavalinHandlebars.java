package ar.edu.utn.frba.dds.server.templates;

import com.github.jknack.handlebars.Handlebars;
import com.github.jknack.handlebars.Helper;
import com.github.jknack.handlebars.Options;
import com.github.jknack.handlebars.Template;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.rendering.FileRenderer;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Map;

public class JavalinHandlebars implements FileRenderer {

  private final Handlebars handlebars;

  public JavalinHandlebars() {
    this.handlebars = new Handlebars();

    // ✅ Registrar helper "eq"
    this.handlebars.registerHelper("eq", new Helper<Object>() {
      @Override
      public Object apply(Object first, Options options) throws IOException {
        Object second = options.param(0);
        boolean equals = (first == null && second == null)
            || (first != null && first.equals(second));
        return equals ? options.fn() : options.inverse();
      }
    });
  }

  @NotNull
  @Override
  public String render(@NotNull String path, @NotNull Map<String, ?> model,
                       @NotNull Context context) {
    Template template = null;
    try {
      template = handlebars.compile("templates/" + path.replace(".hbs", ""));
      return template.apply(model);
    } catch (IOException e) {
      e.printStackTrace();
      context.status(HttpStatus.NOT_FOUND);
      return "No se encuentra la página indicada...";
    }
  }
}