package ar.edu.utn.frba.dds.repositorios;

import ar.edu.utn.frba.dds.models.Usuario;
import io.github.flbulgarelli.jpa.extras.simple.WithSimplePersistenceUnit;
import org.apache.commons.codec.digest.DigestUtils;

public class RepositorioUsuarios implements WithSimplePersistenceUnit {

  //public static RepositorioUsuario INSTANCE = new RepositorioUsuario();

  public void registrar(Usuario usuario) {
    usuario.setPassword(DigestUtils.sha256Hex(usuario.getPassorwd()));

    entityManager().persist(usuario);
  }

  public long contar() {
    return entityManager().createQuery("from Usuario").getResultStream().count();
  }

  public Usuario buscar(String nombre, String contrasenia) {
    return entityManager()
        .createQuery("from Usuario where nombre = :nombre and hashPassorwd = :hashPassorwd"
            , Usuario.class)
        .setParameter("nombre", nombre)
        .setParameter("hashPassorwd", DigestUtils.sha256Hex(contrasenia))
        .getSingleResult();
  }

  public Usuario findById(Long idUser) {
    return entityManager().createQuery("from Usuario where id = :id", Usuario.class)
        .setParameter("id", idUser).getSingleResult();
  }

  public boolean existe(String nombre) {
    return !entityManager()
        .createQuery("from Usuario where nombre = :nombre", Usuario.class)
        .setParameter("nombre", nombre)
        .getResultList()
        .isEmpty();
  }


}
