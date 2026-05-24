package ar.edu.utn.frba.dds.models.fuentes;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.repositorios.RepositorioHechos;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.DiscriminatorColumn;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.ManyToMany;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** JavaDoc. */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "discriminator")
public abstract class FuenteDeDatos {

  @Id
  @GeneratedValue
  private int id;

  String titulo;

  @ManyToMany
  @OnDelete(action = OnDeleteAction.CASCADE)
  public List<Hecho> hechosLocales = new ArrayList<>();

  public List<Hecho> obtenerHechos() {
    return hechosLocales;
  }

  public void actualizar() {}

  public void setId(int id) {
    this.id = id;
  }

  public void setTitulo(String titulo) {
    this.titulo = titulo;
  }

  public int getId() {
    return id;
  }

  public void persistirHechos(List<Hecho> hechos) {
    RepositorioHechos repositorioHechos = new RepositorioHechos();
    hechos.forEach(repositorioHechos::guardar);
  }

  public String getTitulo() {
    return titulo;
  }

  public String getTipo() {
    if (this instanceof FuenteDinamica) {
      return "DINÁMICA";
    } else if (this instanceof FuenteEstatica) {
      return "ESTÁTICA";
    } else if (this instanceof FuenteMetamapaProxy) {
      return "PROXY";
    }
    return "DESCONOCIDA";
  }
}
