package ar.edu.utn.frba.dds.models.algoritmos;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.fuentes.FuenteDeDatos;
import ar.edu.utn.frba.dds.repositorios.RepositorioFuentes;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum AlgoritmoConsenso {
  Absoluto {
    public List<Hecho> consensuar(List<Hecho> hechos) {
      RepositorioFuentes repo = new RepositorioFuentes();
      return hechos.stream()
          .filter(hecho ->
              repo.obtenerTodos().stream()
                  .allMatch(fuente ->
                      fuente.obtenerHechos().stream()
                          .anyMatch(h -> {
                            return h.getId() == hecho.getId();
                          })
                  )
          ).toList();
    }
    public String toString() {
      return "ABSOLUTO";
    }
  }, MayoriaSimple {
    public List<Hecho> consensuar(List<Hecho> hechos) {
      List<Hecho> hechosConsensuados = new ArrayList<>();
      RepositorioFuentes repo = new RepositorioFuentes();

      hechos.forEach(hecho -> {
        long cantidad = repo.obtenerTodos().stream()
            .filter(fuente ->
                fuente.obtenerHechos().stream()
                    .anyMatch(h -> {
                      return h.getId() == hecho.getId();
                    }))
            .count();

        if (cantidad >= (long) (repo.obtenerTodos().size() + 1) / 2) {
          hechosConsensuados.add(hecho);
        }
      });
      return hechosConsensuados;
    }
    public String toString() {
      return "MAYORIA_SIMPLE";
    }
  }, MultiplesMenciones {
    public List<Hecho> consensuar(List<Hecho> hechos) {
      RepositorioFuentes repo = new RepositorioFuentes();
      List<FuenteDeDatos> fuentes = repo.obtenerTodos();

      List<Hecho> consensuados = new ArrayList<>();

      for (Hecho hecho : hechos) {
        long count = fuentes.stream()
            .filter(fuente ->
                fuente.obtenerHechos().stream()
                    .anyMatch(h -> h.getId() == hecho.getId())
            ).count();

        if (count >= 2) {
          consensuados.add(hecho);
        }
      }

      return consensuados;
    }

    public String toString() {
      return "MULTIPLES_MENCIONES";
    }
  };

  public static AlgoritmoConsenso fromString(String nombre) {
    for (AlgoritmoConsenso algoritmo : AlgoritmoConsenso.values()) {
      if (algoritmo.name().equalsIgnoreCase(nombre)) {
        return algoritmo;
      }
    }
    return null;
  }

  public abstract List<Hecho> consensuar(List<Hecho> hechos);
  public abstract String toString();
}
