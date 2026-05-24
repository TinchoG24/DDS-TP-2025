package ar.edu.utn.frba.dds.adapters;

import ar.edu.utn.frba.dds.exceptions.ConvertirContenidoMultimediaException;
import ar.edu.utn.frba.dds.exceptions.SubirImagenException;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import io.javalin.http.UploadedFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Map;

/**
 * Adapter para subir imágenes y videos a Cloudinary.
 * Soporta: jpg, png, gif, bmp, webp, mp4, mov, avi, etc.
 *
 * Para obtener tus credenciales GRATIS:
 * 1. Ve a: https://cloudinary.com/users/register/free
 * 2. Regístrate (gratis, sin tarjeta de crédito)
 * 3. En el Dashboard copia: Cloud name, API Key, API Secret
 * 4. Reemplaza los valores abajo
 */
public class AdapterCloudinary implements AdapterImagenes {

  // ⚠️ CONFIGURA TUS CREDENCIALES DE CLOUDINARY AQUÍ
  // Obtén tus credenciales gratis en: https://cloudinary.com
  private static final String CLOUD_NAME = "dlouhxldo";
  private static final String API_KEY = "781333632121349";
  private static final String API_SECRET = "gJJ4M9FLna4UZmBKtf9r6fOL59w";

  private final Cloudinary cloudinary;

  public AdapterCloudinary() {
    this.cloudinary = new Cloudinary(ObjectUtils.asMap(
        "cloud_name", CLOUD_NAME,
        "api_key", API_KEY,
        "api_secret", API_SECRET
    ));

    // Verificar si las credenciales están configuradas
    if (CLOUD_NAME.equals("tu_cloud_name_aqui")) {
      System.err.println("⚠️ WARNING: Cloudinary no está configurado. Edita las constantes en AdapterCloudinary.java");
    }
  }

  @Override
  public String subirContenido(UploadedFile contenidoMultimedia) {
    File tempFile = null;
    try {
      // Convertir el archivo subido a un archivo temporal sin cerrar el stream original
      tempFile = this.convertirArchivo(contenidoMultimedia);

      System.out.println("Archivo convertido: " + tempFile.getName());

      // Detectar si es imagen o video
      String tipoRecurso = detectarTipoRecurso(contenidoMultimedia.filename());

      Map<String, Object> uploadResult;

      if ("video".equals(tipoRecurso)) {
        // Subir como video
        uploadResult = cloudinary.uploader().upload(tempFile, ObjectUtils.asMap(
            "resource_type", "video",
            "folder", "hechos/videos"
        ));
        System.out.println("✅ Video subido exitosamente");
      } else {
        // Subir como imagen
        uploadResult = cloudinary.uploader().upload(tempFile, ObjectUtils.asMap(
            "resource_type", "image",
            "folder", "hechos/imagenes"
        ));
        System.out.println("✅ Imagen subida exitosamente");
      }

      // Obtener la URL del archivo subido
      String url = (String) uploadResult.get("secure_url");

      System.out.println("URL del archivo: " + url);

      return url;

    } catch (IOException e) {
      System.out.println("❌ Error al subir archivo: " + e.getMessage());
      e.printStackTrace();
      throw new SubirImagenException("Error al subir archivo a Cloudinary: " + e.getMessage());
    } finally {
      // Eliminar archivo temporal en el bloque finally para asegurar limpieza
      if (tempFile != null && tempFile.exists()) {
        try {
          Files.delete(tempFile.toPath());
        } catch (IOException e) {
          System.err.println("Warning: No se pudo eliminar archivo temporal: " + e.getMessage());
        }
      }
    }
  }

  /**
   * Detecta si el archivo es imagen o video basándose en su extensión.
   */
  private String detectarTipoRecurso(String filename) {
    if (filename == null) {
      return "image"; // Por defecto, asumir imagen
    }

    String extension = filename.toLowerCase();

    // Extensiones de video
    if (extension.endsWith(".mp4") || extension.endsWith(".mov") ||
        extension.endsWith(".avi") || extension.endsWith(".wmv") ||
        extension.endsWith(".flv") || extension.endsWith(".webm") ||
        extension.endsWith(".mkv") || extension.endsWith(".m4v")) {
      return "video";
    }

    // Por defecto, asumir que es imagen
    return "image";
  }

  /**
   * Valida si el archivo es multimedia válido (imagen o video).
   */
  public boolean esMultimediaValido(String filename) {
    if (filename == null) {
      return false;
    }

    String lower = filename.toLowerCase();

    // Imágenes
    boolean esImagen = lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
        lower.endsWith(".png") || lower.endsWith(".gif") ||
        lower.endsWith(".bmp") || lower.endsWith(".webp");

    // Videos
    boolean esVideo = lower.endsWith(".mp4") || lower.endsWith(".mov") ||
        lower.endsWith(".avi") || lower.endsWith(".wmv") ||
        lower.endsWith(".flv") || lower.endsWith(".webm") ||
        lower.endsWith(".mkv") || lower.endsWith(".m4v");

    return esImagen || esVideo;
  }

  /**
   * Convierte el UploadedFile a un archivo temporal sin cerrar el stream original.
   */
  File convertirArchivo(UploadedFile file) {
    try {
      // Leer los bytes sin cerrar el stream (Javalin lo maneja)
      byte[] fileBytes = readBytesFromInputStream(file.content());

      // Crear archivo temporal
      File tempFile = Files.createTempFile("cloudinary-upload-", "-" + file.filename()).toFile();

      // Escribir los bytes en el archivo temporal
      try (FileOutputStream fos = new FileOutputStream(tempFile)) {
        fos.write(fileBytes);
      }

      return tempFile;
    } catch (Exception e) {
      throw new ConvertirContenidoMultimediaException("Error al convertir archivo: " + e.getMessage());
    }
  }

  /**
   * Lee los bytes de un InputStream sin cerrarlo (para que Javalin lo maneje).
   */
  private byte[] readBytesFromInputStream(InputStream inputStream) throws Exception {
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    int nRead;
    byte[] data = new byte[8192];

    while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
      buffer.write(data, 0, nRead);
    }

    buffer.flush();
    return buffer.toByteArray();
  }
}
