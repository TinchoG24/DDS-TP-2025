package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.repositorios.RepositorioFuentes;
import ar.edu.utn.frba.dds.exceptions.HechoNoEncontradoException;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDinamica;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FuenteDinamicaTest {
  RepositorioFuentes repoFuentes;

  @BeforeEach
  public void setUp() {
    repoFuentes = new RepositorioFuentes();
  }

  @Test
  @DisplayName("Intentar editar un hecho que no existe arroja excepcion.")
  void EditarHechoQueNoExisteArrojaError() {

    Hecho hechoOriginal = new Hecho("Hecho de prueba","Provincia1","TipoLugar1", "Colision vehiculo-vehiculo",
        "Colisiones", 25.45, 55.65, LocalDateTime.now(), null);
    Hecho hechoModificada = new Hecho("Hecho de prueba1", "Provincia2","TipoLugar2","Colision vehiculo-vehiculo1",
        "Colisiones", 25.45, 55.65, LocalDateTime.now(), null);
    FuenteDinamica fuente = new FuenteDinamica();

    assertThrows(HechoNoEncontradoException.class,
        () -> fuente.editarHecho(hechoOriginal,hechoModificada,null));
  }

  @Test
  @DisplayName("Crear hecho anonimo a partir de fuente dinamica.")
  void crearHechoApartirDeFuenteDinamica() {

    Hecho hecho = new Hecho("Hecho de prueba", "Provincia1","TipoLugar1","Colision vehiculo-vehiculo",
        "Colisiones", 25.45, 55.65, LocalDateTime.now(), null);
    FuenteDinamica fuente = new FuenteDinamica();
    fuente.subirHechoAnonimo(hecho);

    assertTrue(fuente.hechosLocales.contains(hecho));
  }

  @Test
  @DisplayName("Crear hecho registrado a partir de fuente dinamica.")
  void consultarSobreSiUnHecho() {
    Hecho hecho = new Hecho("Hecho de prueba", "Provincia1","TipoLugar1","Colision vehiculo-vehiculo",
        "Colisiones", 25.45, 55.65, LocalDateTime.now(), null);

    FuenteDinamica fuente = new FuenteDinamica();
    fuente.subirHechoRegistrado(hecho, null);

    assertTrue(fuente.hechosLocales.contains(hecho));

  }
}
