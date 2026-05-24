package db;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import io.github.flbulgarelli.jpa.extras.test.SimplePersistenceTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import javax.persistence.NoResultException;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;

public class HechosTest implements SimplePersistenceTest, WithSimplePersistenceUnit{
  RepositorioHechos repoHechos;
  Hecho hecho1;
  Hecho hecho2;
  Hecho hecho3;

  @BeforeEach
  public void setUp() {
    entityManager().clear();

    repoHechos = new RepositorioHechos();

    hecho1 = new Hecho("Choque en Bs As", "Provincia1", "tipoLugar1","Descripcion 1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    hecho2 = new Hecho("Choque en Neuquen", "Provincia2", "TipoLugar2", "Descripcion 2", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    hecho3 = new Hecho("Incendio en CABA", "Provincia3", "TipoLugar3", "Descripcion 3", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
  }

  @Test
  public void hechoBuscadoPorFulltext() {

    withTransaction(() -> {
      repoHechos.guardar(hecho1);
    });

    assertEquals(1, repoHechos.buscarPorFullText("choque").size());

    withTransaction(() -> {
      repoHechos.eliminar(hecho1);
    });
    entityManager().getTransaction().begin();
  }

  @Test
  public void hechoBuscadoPorFulltextMasDeUno() {

    withTransaction(() -> {
      repoHechos.guardar(hecho1);
      repoHechos.guardar(hecho2);
      repoHechos.guardar(hecho3);
    });

    assertEquals(2, repoHechos.buscarPorFullText("choque").size());

    withTransaction(() -> {
      repoHechos.eliminar(hecho1);
      repoHechos.eliminar(hecho2);
      repoHechos.eliminar(hecho3);
    });
    entityManager().getTransaction().begin();
  }

  @Test
  public void sePuedePersistirUnHecho() {

    repoHechos.guardar(hecho1);

    assertEquals(hecho1.getId(), repoHechos.buscarPorid(hecho1.getId()).getId());
    assertEquals(1, repoHechos.obtenerTodos().size());

    repoHechos.eliminar(hecho1);
  }

  @Test
  public void sePuedeEliminarUnHechoPersistido() {

    repoHechos.guardar(hecho1);

    assertEquals(1, repoHechos.obtenerTodos().size());

    repoHechos.eliminar(hecho1);

    assertEquals(0, repoHechos.obtenerTodos().size());
    assertThrows(NoResultException.class, () -> repoHechos.buscarPorid(hecho1.getId()));
  }
}
