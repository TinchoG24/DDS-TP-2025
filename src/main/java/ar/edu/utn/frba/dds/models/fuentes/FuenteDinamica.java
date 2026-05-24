package ar.edu.utn.frba.dds.models.fuentes;

import ar.edu.utn.frba.dds.models.EstadoHecho;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.OrigenHecho;
import ar.edu.utn.frba.dds.exceptions.HechoNoEncontradoException;
import ar.edu.utn.frba.dds.exceptions.NoPuedeEditarException;
import ar.edu.utn.frba.dds.models.Usuario;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

@Entity
@DiscriminatorValue("DINAMICA")
public class FuenteDinamica extends FuenteDeDatos {

  public FuenteDinamica() {
  }

  public FuenteDinamica(String titulo) {
    this.titulo = titulo;
  }

  public void subirHechoAnonimo(Hecho hecho) {
    hecho.setEstado(EstadoHecho.PENDIENTE);
    hecho.setOrigen(OrigenHecho.ANONIMO);
    hecho.setFechaDeCarga(Objects.requireNonNullElseGet(hecho.getFechaDeCarga(), LocalDateTime::now));

    RepositorioHechos repositorioHechos = new RepositorioHechos();
    repositorioHechos.guardar(hecho);

    hechosLocales.add(hecho);
  }

  public void subirHechoRegistrado(Hecho hecho, Usuario autor) {
    hecho.setEstado(EstadoHecho.PENDIENTE);
    hecho.setOrigen(OrigenHecho.REGISTRADO);
    hecho.setFechaDeCarga(Objects.requireNonNullElseGet(hecho.getFechaDeCarga(), LocalDateTime::now));
    hecho.setAutor(autor);

    RepositorioHechos repositorioHechos = new RepositorioHechos();
    repositorioHechos.guardar(hecho);

    hechosLocales.add(hecho);
  }

  public void editarHecho(Hecho hechoOriginal, Hecho hechoModificado, Usuario usuario) {

    if (!hechosLocales.contains(hechoOriginal)) {
      throw new HechoNoEncontradoException("El hecho no existe en la fuente de datos.");
    }

    if (hechoOriginal.puedeEditar(usuario)) {
      hechoOriginal.setTitulo(hechoModificado.getTitulo());
      hechoOriginal.setDescripcion(hechoModificado.getDescripcion());
      hechoOriginal.setCategoria(hechoModificado.getCategoria());
      hechoOriginal.setLatitud(hechoModificado.getLatitud());
      hechoOriginal.setLongitud(hechoModificado.getLongitud());
      hechoOriginal.setFecha(hechoModificado.getFecha());
      // No se actualiza origen ni fecha de carga
    } else {
      throw new NoPuedeEditarException("El hecho no puede ser modificado.");
    }
  }

  @Override
  public List<Hecho> obtenerHechos() {
    return hechosLocales;
  }

}
