package ar.edu.utn.frba.dds.adapters;

import io.javalin.http.UploadedFile;


public interface AdapterImagenes {
  public String subirContenido(UploadedFile imagen);
}
