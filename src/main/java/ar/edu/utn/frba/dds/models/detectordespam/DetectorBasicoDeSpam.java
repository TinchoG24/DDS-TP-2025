package ar.edu.utn.frba.dds.models.detectordespam;

import java.util.Arrays;
import java.util.List;

public class DetectorBasicoDeSpam implements DetectorDeSpam {

  private static final List<String> PALABRAS_PROHIBIDAS = Arrays.asList(
      "gratis", "dinero", "urgente", "haz clic", "oferta", "promoción", "compra ya"
  );

  @Override
  public Boolean esSpam(String descripcion) {
    if (descripcion == null || descripcion.trim().isEmpty()) {
      return true;
    }

    String texto = descripcion.trim().toLowerCase();

    // Regla 1: Menos de 5 palabras
    int cantidadPalabras = texto.split("\\s+").length;
    if (cantidadPalabras < 5) {
      return true;
    }

    // Regla 2: Contiene palabras prohibidas
    for (String palabra : PALABRAS_PROHIBIDAS) {
      if (texto.contains(palabra)) {
        return true;
      }
    }

    // Regla 3: Solo símbolos o letras repetidas (opcional)
    if (texto.matches("[!@#$%^&*()_+=\\-{}\\[\\]:;\"'<>,.?/|\\\\]+")) {
      return true;
    }

    return false;
  }
}
