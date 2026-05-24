package ar.edu.utn.frba.dds.models;

import ar.edu.utn.frba.dds.models.algoritmos.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.exceptions.CreacionColeccionInvalidaException;
import ar.edu.utn.frba.dds.models.filtros.Filtro;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDeDatos;
import ar.edu.utn.frba.dds.repositorios.RepositorioColecciones;
import ar.edu.utn.frba.dds.repositorios.RepositorioSolicitudes;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** JavaDoc. */
@Entity
public class Coleccion {

  @Id
  @GeneratedValue
  private int id;

  @ManyToOne
  @OnDelete(action = OnDeleteAction.CASCADE)
  public FuenteDeDatos fuente;

  public String titulo;

  public String descripcion;

  public String categoria;

  @Enumerated(EnumType.ORDINAL)
  public AlgoritmoConsenso algoritmo;

  @ManyToMany
  @OnDelete(action = OnDeleteAction.CASCADE)
  public List<Hecho> hechosConsensuados = new ArrayList<>();

  // TODO: BUILDER, ya es demasiado!

  public Coleccion() {
  }

  public Coleccion(FuenteDeDatos fuente, String titulo, String descripcion, String categoria) {
    this.fuente = fuente;
    this.titulo = titulo;
    this.descripcion = descripcion;
    this.categoria = categoria;
    this.algoritmo = null;

    if (fuente == null || categoria == null
        || categoria.isEmpty() || titulo == null || titulo.isEmpty()) {
      throw new CreacionColeccionInvalidaException("Coleccion invalida detectada en constructor");
    }
  }

  public Coleccion(FuenteDeDatos fuente, String titulo,
                   String descripcion, String categoria, AlgoritmoConsenso algoritmo) {
    this.fuente = fuente;
    this.titulo = titulo;
    this.descripcion = descripcion;
    this.categoria = categoria;
    this.algoritmo = algoritmo;

    if (fuente == null || categoria == null
        || categoria.isEmpty() || titulo == null || titulo.isEmpty()) {
      throw new CreacionColeccionInvalidaException("Coleccion invalida detectada en constructor");
    }
    RepositorioColecciones repo = new RepositorioColecciones();

    repo.guardar(this);
  }

  public int getId() {
    return this.id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getTitulo() {
    return titulo;
  }

  public void setTitulo(String titulo) {
    this.titulo = titulo;
  }

  public String getCategoria() {
    return this.categoria;
  }

  public void setCategoria(String categoria) {
    this.categoria = categoria;
  }

  public String getDescripcion() {
    return this.descripcion;
  }

  public void setDescripcion(String descripcion) {
    this.descripcion = descripcion;
  }

  public AlgoritmoConsenso getAlgoritmo() {
    return this.algoritmo;
  }

  public void setAlgoritmo(AlgoritmoConsenso algoritmo) {
    this.algoritmo = algoritmo;
  }

  public FuenteDeDatos getFuente() {
    return this.fuente;
  }

  public List<Hecho> navegar(Boolean esCurado) {

    if (esCurado) {
      return this.hechosConsensuados;
    } else {
      // Filtrar primero por categoría de la colección, luego por hechos eliminados
      List<Hecho> hechosDeLaFuente = this.fuente.obtenerHechos();
      List<Hecho> hechosPorCategoria = this.filtrarPorCategoria(hechosDeLaFuente);
      return this.filtrarHechosEliminados(hechosPorCategoria);
    }
  }

  public List<Hecho> navegarConFiltros(List<Filtro> filtrosAaplicar, Boolean esCurado) {
    return this.filtrarColeccion(this.navegar(esCurado), filtrosAaplicar);
  }

  private List<Hecho> filtrarPorCategoria(List<Hecho> hechos) {
    List<Hecho> hechosFiltrados = new ArrayList<>();

    for (Hecho hecho : hechos) {
      if (hecho.getCategoria() != null && hecho.getCategoria().equalsIgnoreCase(this.categoria)) {
        hechosFiltrados.add(hecho);
      }
    }

    return hechosFiltrados;
  }

  private List<Hecho> filtrarHechosEliminados(List<Hecho> hechos) {
    List<Hecho> hechosFiltrados = new ArrayList<>();

    for (Hecho hecho : hechos) {
      if (hecho.getEstado() != EstadoHecho.ELIMINADO) {
        hechosFiltrados.add(hecho);
      }
    }

    return hechosFiltrados;
  }

  public List<Hecho> filtrarSegunSolicitudes(List<Hecho> hechos) {
    List<Hecho> hechosFiltrados = new ArrayList<>(hechos);
    RepositorioSolicitudes repo = new RepositorioSolicitudes();

    for (SolicitudEliminacion solicitud : repo.solicitudesAprobadas()) {

      hechosFiltrados.removeIf((hecho) -> solicitud.getHecho().comparar(hecho));
    }

    return hechosFiltrados;
  }

  public List<Hecho> filtrarColeccion(List<Hecho> hechos, List<Filtro> filtrosAaplicar) {

    List<Hecho> hechosFiltrados = new ArrayList<>(hechos);

    for (Filtro filtro : filtrosAaplicar) {
      hechosFiltrados.removeIf((hecho) -> !filtro.filtrarSegunCondicion(hecho));
    }

    return hechosFiltrados;
  }

  public void consensuarColeccion() {
    if (algoritmo != null) {
      this.hechosConsensuados = new ArrayList<>(
          this.algoritmo.consensuar(this.fuente.obtenerHechos()));
    }

    RepositorioColecciones repo = new RepositorioColecciones();
    repo.actualizar(this);
  }
}
