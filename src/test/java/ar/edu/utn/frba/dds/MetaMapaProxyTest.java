package ar.edu.utn.frba.dds;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.fuentes.FuenteMetamapaProxy;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

public class MetaMapaProxyTest {


  @Test
  @DisplayName("Se puede solicitar un Hecho a otro metaMapa")
  void solicitarHechoApartirDeFuenteMetamapaProxy() {
    Client clienteMock = mock(Client.class);
    WebTarget webTarget = mock(WebTarget.class);
    Invocation.Builder builderMock = mock(Invocation.Builder.class);
    Response response = mock(Response.class);

    String baseUrl = "/Testing/URL";
    FuenteMetamapaProxy metaMapa = new FuenteMetamapaProxy(baseUrl, clienteMock, null);

    when(clienteMock.target(baseUrl)).thenReturn(webTarget);
    when(webTarget.path("/hechos")).thenReturn(webTarget);
    when(webTarget.request(MediaType.APPLICATION_JSON)).thenReturn(builderMock);
    when(builderMock.get()).thenReturn(response);
    when(response.getStatus()).thenReturn(200);
    when(response.readEntity(String.class)).thenReturn(
        "[{ \"titulo\": \"Colision Vehiculo Vehiculo\", " +
            "\"descripcion\": \"Colision entre dos vehiculos\", " +
            "\"categoria\": \"Colision\", \"latitud\": 55.55, " +
            "\"longitud\": 45.35, \"fecha\": \"15/04/2025 00:00:00\", " +
            "\"fechaDeCarga\": \"16/04/2025 00:00:00\" }]"
    );

    metaMapa.actualizar();

    assertDoesNotThrow(() -> {
      List<Hecho> hechos = metaMapa.obtenerHechos();
      assertEquals(1, hechos.size());
      Hecho hecho = hechos.get(0);
      assertEquals("Colision Vehiculo Vehiculo", hecho.getTitulo());
      assertEquals("Colision entre dos vehiculos", hecho.getDescripcion());
    });
  }
}
