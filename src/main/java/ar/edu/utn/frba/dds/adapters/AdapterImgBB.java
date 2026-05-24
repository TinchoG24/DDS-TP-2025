package ar.edu.utn.frba.dds.adapters;

import ar.edu.utn.frba.dds.exceptions.ConvertirContenidoMultimediaException;
import ar.edu.utn.frba.dds.exceptions.SubirImagenException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.http.UploadedFile;

import java.io.File;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.Map;

public class AdapterImgBB implements AdapterImagenes {

  private static final String API_KEY = "51f395719a7fd0ded953022ba4f34cce";
  private static final String API_URL = "https://api.imgbb.com/1/upload";

  @Override
  public String subirContenido(UploadedFile contenidoMultimedia) {
    try {
      // Leer los bytes del archivo subido
      byte[] imageBytes = contenidoMultimedia.content().readAllBytes();

      // Convertir a Base64
      String base64Image = Base64.getEncoder().encodeToString(imageBytes);

      // Construir el cuerpo de la petición en formato application/x-www-form-urlencoded
      String requestBody = "key=" + URLEncoder.encode(API_KEY, StandardCharsets.UTF_8) +
          "&image=" + URLEncoder.encode(base64Image, StandardCharsets.UTF_8);

      // Si quieres incluir el nombre del archivo (opcional):
      if (contenidoMultimedia.filename() != null && !contenidoMultimedia.filename().isEmpty()) {
        requestBody += "&name=" + URLEncoder.encode(contenidoMultimedia.filename(), StandardCharsets.UTF_8);
      }

      // Crear cliente HTTP
      HttpClient client = HttpClient.newHttpClient();

      // Crear la petición
      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create(API_URL))
          .header("Content-Type", "application/x-www-form-urlencoded")
          .POST(HttpRequest.BodyPublishers.ofString(requestBody))
          .build();

      // Enviar la petición
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

      System.out.println("Response status: " + response.statusCode());
      System.out.println("Response body: " + response.body());

      // Verificar que la respuesta fue exitosa
      if (response.statusCode() != 200) {
        throw new SubirImagenException("Error al subir imagen. Status: " + response.statusCode() +
            ", Response: " + response.body());
      }

      // Parsear la respuesta JSON
      ObjectMapper mapper = new ObjectMapper();
      Map<String, Object> jsonMap = mapper.readValue(response.body(), Map.class);

      // Verificar que la subida fue exitosa
      Boolean success = (Boolean) jsonMap.get("success");
      if (success == null || !success) {
        throw new SubirImagenException("ImgBB retornó error: " + response.body());
      }

      // Extraer la URL de la imagen
      Map<String, Object> data = (Map<String, Object>) jsonMap.get("data");
      String imageUrl = data.get("url").toString();

      System.out.println("Imagen subida exitosamente: " + imageUrl);

      return imageUrl;

    } catch (SubirImagenException e) {
      throw e;
    } catch (Exception e) {
      System.out.println("Error al subir imagen: " + e.getMessage());
      e.printStackTrace();
      throw new SubirImagenException("Error al subir imagen: " + e.getMessage());
    }
  }

  // Método alternativo si necesitas usar archivos temporales
  File convertirArchivo(UploadedFile file) {
    try {
      Path tempFile = Files.createTempFile("upload-", "-" + file.filename());
      Files.copy(file.content(), tempFile, StandardCopyOption.REPLACE_EXISTING);
      return tempFile.toFile();
    } catch (Exception e) {
      throw new ConvertirContenidoMultimediaException(e.getMessage());
    }
  }
}

