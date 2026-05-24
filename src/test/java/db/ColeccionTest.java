package db;

import ar.edu.utn.frba.dds.exceptions.ColeccionNoEncontradaException;
import ar.edu.utn.frba.dds.models.Coleccion;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDinamica;
import ar.edu.utn.frba.dds.repositorios.RepositorioColecciones;
import ar.edu.utn.frba.dds.repositorios.RepositorioFuentes;
import io.github.flbulgarelli.jpa.extras.test.SimplePersistenceTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import javax.persistence.NoResultException;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ColeccionTest implements SimplePersistenceTest {

  @BeforeEach
  void init() {
    entityManager().clear();
  }

  @Test
  public void sePuedePersistirColeccion() {
    RepositorioColecciones repoCole = new RepositorioColecciones();
    RepositorioFuentes repoFuente = new RepositorioFuentes();

    FuenteDinamica fuente = new FuenteDinamica();
    Coleccion coleccion = new Coleccion(fuente, "Coleccion De Prueba", "Descripcion de prueba", "Categoria");

    Hecho hecho1 = new Hecho("Titulo1", "Provincia1","TipoLugar1","Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho2 = new Hecho("Titulo2", "Provincia2","TipoLugar2", "Descripcion2", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho3 = new Hecho("Titulo3", "Provincia3","TipoLugar3", "Descripcion3", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);

    fuente.subirHechoRegistrado(hecho1, null);
    fuente.subirHechoAnonimo(hecho2);
    fuente.subirHechoAnonimo(hecho3);

    repoFuente.guardar(fuente);

    repoCole.guardar(coleccion);

    assertEquals(coleccion.getId(), repoCole.buscarPorId(coleccion.getId()).getId());
    assertEquals(3, repoCole.buscarPorId(coleccion.getId()).navegar(false).size());

    repoFuente.eliminar(fuente);
    repoCole.eliminar(coleccion);
  }

  @Test
  public void coleccionPersistidaSeElimina(){
    RepositorioColecciones repoCole = new RepositorioColecciones();
    RepositorioFuentes repoFuente = new RepositorioFuentes();
    FuenteDinamica fuente = new FuenteDinamica();
    Coleccion coleccion = new Coleccion(fuente, "Coleccion De Prueba", "Descripcion de prueba", "Categoria");

    Hecho hecho1 = new Hecho("Titulo1", "Provincia1","TipoLugar1","Descripcion1", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho2 = new Hecho("Titulo2", "Provincia2","TipoLugar2", "Descripcion2", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);
    Hecho hecho3 = new Hecho("Titulo3", "Provincia3","TipoLugar3", "Descripcion3", "Categoria", 55.45, 45.55, LocalDateTime.now(), null);

    fuente.subirHechoRegistrado(hecho1, null);
    fuente.subirHechoAnonimo(hecho2);
    fuente.subirHechoAnonimo(hecho3);

    repoFuente.guardar(fuente);

    repoCole.guardar(coleccion);

    repoCole.eliminar(coleccion);

    assertThrows(ColeccionNoEncontradaException.class,() -> repoCole.buscarPorId(coleccion.getId()));
    assertEquals(0, repoCole.obtenerTodos().size());

    repoFuente.eliminar(fuente);
  }
}










