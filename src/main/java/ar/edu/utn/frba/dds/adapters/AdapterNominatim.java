package ar.edu.utn.frba.dds.adapters;

import java.net.*;
import java.net.http.*;
import java.net.http.HttpResponse.BodyHandlers;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import ar.edu.utn.frba.dds.exceptions.GeocodeFalla;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ArrayNode;

public class AdapterNominatim implements AdapterGeodecode {

  @Override
  public Map<String, Double> obtenerLatLon(String direccion, String localidad, String Provincia) {

    String dirCompleta = direccion + ", " + localidad + ", " + Provincia;

    try {

      Map<String, Double> latLon = new HashMap<>();

      HttpClient http = HttpClient.newHttpClient();
      ObjectMapper M = new ObjectMapper();

      String encoded = URLEncoder.encode(dirCompleta, java.nio.charset.StandardCharsets.UTF_8);
      String url = "https://nominatim.openstreetmap.org/search?q=" + encoded + "&format=json&limit=1&addressdetails=0&accept-language=es";
      HttpRequest req = HttpRequest.newBuilder()
          .uri(URI.create(url))
          .header("User-Agent", "Metamapa/1.0 (ffemenia@frba.utn.edu.ar)") // obligatorio en la práctica
          .GET()
          .build();

      HttpResponse<String> resp = http.send(req, BodyHandlers.ofString());
      if (resp.statusCode() != 200) throw new IOException("HTTP " + resp.statusCode());

      ArrayNode arr = (ArrayNode) M.readTree(resp.body());
      if (arr.isEmpty()) return null;
      var node = arr.get(0);

      latLon.put("latitud", node.get("lat").asDouble());
      latLon.put("longitud", node.get("lon").asDouble());

      return latLon;
    } catch (Exception e) {
      throw new GeocodeFalla("Error al realizar la geodecodificacion");
    }

  }

  @Override
  public String obtenerDireccion(Double latitud, Double longitud) {
    try {
      HttpClient http = HttpClient.newHttpClient();
      ObjectMapper M = new ObjectMapper();

      String url = "https://nominatim.openstreetmap.org/reverse?lat=" + latitud + "&lon=" + longitud + "&format=json&accept-language=es";
      HttpRequest req = HttpRequest.newBuilder()
          .uri(URI.create(url))
          .header("User-Agent", "Metamapa/1.0 (ffemenia@frba.utn.edu.ar)")
          .GET()
          .build();

      HttpResponse<String> resp = http.send(req, BodyHandlers.ofString());
      if (resp.statusCode() != 200) throw new IOException("HTTP " + resp.statusCode());

      JsonNode node = M.readTree(resp.body());

      if (node.has("display_name")) {
        return node.get("display_name").asText();
      }

      return "Dirección no disponible";
    } catch (Exception e) {
      return "Dirección no disponible";
    }
  }
}
