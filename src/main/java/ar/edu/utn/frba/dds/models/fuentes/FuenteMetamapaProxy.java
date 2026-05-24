package ar.edu.utn.frba.dds.models.fuentes;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.OrigenHecho;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.StringReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.Transient;


@Entity
@DiscriminatorValue("METAMAPAPROXY")
public class FuenteMetamapaProxy extends FuenteDeDatos {

  private String baseUrl = null;
  @Transient
  private Client client = null;

  public FuenteMetamapaProxy(String baseUrl, Client client, String titulo) {
    this.baseUrl = baseUrl;
    this.client = client;
    this.titulo = titulo;
  }

  public FuenteMetamapaProxy() {
  }

  @Override
  public void actualizar() {
    WebTarget target = client.target(baseUrl).path("/hechos");

    Response response = target.request(MediaType.APPLICATION_JSON).get();

    if (response.getStatus() != 200) {
      throw new RuntimeException("Error: código HTTP " + response.getStatus());
    }

    String json = response.readEntity(String.class);
    response.close();

    JsonReader reader = Json.createReader(new StringReader(json));
    JsonArray jsonArray = reader.readArray();

    List<Hecho> hechosObtenidos = jsonToHecho(jsonArray);

    List<Hecho> hechosNuevos = hechosObtenidos.stream().filter(h ->
        !hechosLocales.contains(h)).toList();

    this.persistirHechos(hechosNuevos);
    this.hechosLocales.addAll(hechosNuevos);
  }

  private List<Hecho> jsonToHecho(JsonArray json) {
    List<Hecho> hechos = new ArrayList<>();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    for (JsonObject jsonObj : json.getValuesAs(JsonObject.class)) {
      Hecho hecho = new Hecho();

      hecho.setTitulo(jsonObj.getString("titulo", null));
      hecho.setDescripcion(jsonObj.getString("descripcion", null));
      hecho.setCategoria(jsonObj.getString("categoria", null));
      hecho.setLatitud(jsonObj.getJsonNumber("latitud").doubleValue());
      hecho.setLongitud(jsonObj.getJsonNumber("longitud").doubleValue());

      String fechaStr = jsonObj.getString("fecha", null);
      if (fechaStr != null) {
        hecho.setFecha(LocalDateTime.parse(fechaStr, formatter));
      }

      String cargaStr = jsonObj.getString("fechaDeCarga", null);
      if (cargaStr != null) {
        hecho.setFechaDeCarga(LocalDateTime.parse(cargaStr, formatter));
      }

      hecho.setOrigen(OrigenHecho.PROXY);
      hechos.add(hecho);
    }
    return hechos;
  }

  public void setUrl(String url) {
    this.baseUrl = url;
  }

  public void setTitulo(String titulo) {
    this.titulo = titulo;
  }
  public String getBaseUrl() {
    return baseUrl;
  }

}



