package ar.edu.utn.frba.dds.adapters;

import java.util.Map;

public interface AdapterGeodecode {
  public Map<String, Double> obtenerLatLon(String direccion, String localidad, String provincia);
  public String obtenerDireccion(Double latitud, Double longitud);
}
