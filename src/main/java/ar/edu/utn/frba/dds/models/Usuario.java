package ar.edu.utn.frba.dds.models;


import javax.persistence.*;

@Entity
public class Usuario {

  @Id
  @GeneratedValue
  private Long id;
  private String hashPassorwd;
  private String nombre;

  @Enumerated(EnumType.STRING)
  private Rol rol;

  public Usuario() {
  }

  public Usuario(String nombre, String password, Rol rol) {
    super();
    this.nombre = nombre;
    this.hashPassorwd = password;
    this.rol = rol;
  }

  public Long getId() {
    return id;
  }

  public Rol getRol() {
    return this.rol;
  }

  public String getNombre() {
    return nombre;
  }

  public String getPassorwd() {
    return hashPassorwd;
  }

  public void setPassword(String password) {
    this.hashPassorwd = password;
  }

  public boolean esAdmin() {
    return rol == Rol.ADMIN;
  }

}
