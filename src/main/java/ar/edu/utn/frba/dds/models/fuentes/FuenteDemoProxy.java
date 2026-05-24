package ar.edu.utn.frba.dds.models.fuentes;

import ar.edu.utn.frba.dds.models.EstadoHecho;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.OrigenHecho;
import ar.edu.utn.frba.dds.models.Usuario;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.Transient;

@Entity
@DiscriminatorValue("DEMOPROXY")
public class FuenteDemoProxy extends FuenteDeDatos {

  @Transient
  private Conexion conexion;

  private String baseUrl;

  private LocalDate ultimaConsulta;

  public FuenteDemoProxy(Conexion conexion, String url, String titulo) {
    this.conexion = conexion;
    this.hechosLocales = new ArrayList<>();
    this.ultimaConsulta = LocalDate.now();
    this.baseUrl = url;
    this.titulo = titulo;
  }

  public FuenteDemoProxy() {}

  @Override
  public void actualizar() {
    URL url;
    try {
      url = new URL(this.baseUrl);
    } catch (MalformedURLException e) {
      throw new RuntimeException(e);
    }

    Map<String, Object> hecho = conexion.siguienteHecho(url, ultimaConsulta);
    ultimaConsulta = LocalDate.now();

    while (hecho != null) {
      Hecho nuevoHecho = mapearDatosAhecho(hecho);
      hechosLocales.add(nuevoHecho);

      hecho = conexion.siguienteHecho(url, ultimaConsulta);
    }
  }

  private Hecho mapearDatosAhecho(Map<String, Object> datos) {
    // Implementar mapeo de Map<String,Object> a Hecho
    // Ejemplo muy simple:
    Hecho hecho = new Hecho();
    hecho.setTitulo((String) datos.get("titulo"));
    hecho.setDescripcion((String) datos.get("descripcion"));
    hecho.setCategoria((String) datos.get("categoria"));
    hecho.setLatitud((Double) datos.get("latitud"));
    hecho.setLongitud((Double) datos.get("longitud"));
    hecho.setFecha((LocalDateTime) datos.get("fecha"));
    hecho.setFechaDeCarga(LocalDateTime.now());
    hecho.setOrigen((OrigenHecho) datos.get("origen"));
    hecho.setAutor((Usuario) datos.get("autor"));
    hecho.setEstado(EstadoHecho.PENDIENTE); // Asignar estado por defecto

    return hecho;
  }
}
