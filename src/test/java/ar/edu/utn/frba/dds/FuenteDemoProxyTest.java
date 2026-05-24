package ar.edu.utn.frba.dds;

import static org.junit.jupiter.api.Assertions.*;

import ar.edu.utn.frba.dds.models.fuentes.Conexion;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDemoProxy;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


public class FuenteDemoProxyTest {

  @Test
  @DisplayName("Solicito los hechos a una fuete demo con menos de una hora de antiguedad")
  void solicitarHechosFuenteDemo()  {
    Conexion conexion = mock(Conexion.class);

    Map<String, Object> diccionario = new HashMap<>();

    diccionario.put("titulo", "Titulo Prueba");
    diccionario.put("descripcion", "Descripcion Prueba");
    diccionario.put("categoria", "Categoria Prueba");
    diccionario.put("latitud", 55.45);
    diccionario.put("longitud", 45.55);
    diccionario.put("fecha", LocalDateTime.now());

    when(conexion.siguienteHecho(any(), any())).thenReturn(diccionario).thenReturn(null);

    FuenteDemoProxy fuente = new FuenteDemoProxy(conexion, "http:localhost:3000", null);

    fuente.actualizar();

    assertEquals(1, fuente.obtenerHechos().size());

  }

  @Test
  @DisplayName("Solicito los hechos a una fuente demo pero retorna null porque no hay hechos nuevos")
  void noHayHechosNuevosParaAgregar() {
    Conexion conexion = mock(Conexion.class);
    when(conexion.siguienteHecho(any(), any())).thenReturn(null);

    FuenteDemoProxy fuente = new FuenteDemoProxy(conexion, "http:localhost:3000", null);

    assertEquals( 0, fuente.obtenerHechos().size());
  }
}
