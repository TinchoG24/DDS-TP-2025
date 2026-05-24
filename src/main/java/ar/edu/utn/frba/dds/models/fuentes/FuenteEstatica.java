package ar.edu.utn.frba.dds.models.fuentes;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.lecturacsv.LectorCsv;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

@Entity
@DiscriminatorValue("ESTATICA")
public class FuenteEstatica extends FuenteDeDatos {
  public String rutaArchivo;

  public FuenteEstatica(LectorCsv lector, String titulo) {
    this.rutaArchivo = lector.changeFormatCsv();
    this.titulo = titulo;
    this.hechosLocales = loadHechos();
  }

  public FuenteEstatica() {
  }

  private List<Hecho> loadHechos() {
    File archivo = new File(this.rutaArchivo);

    try (Reader reader = new InputStreamReader(
        new FileInputStream(archivo), StandardCharsets.UTF_8)) {
      CsvToBean<Hecho> csvToBean = new CsvToBeanBuilder<Hecho>(reader)
          .withType(Hecho.class)
          .withSeparator(';')
          .withIgnoreLeadingWhiteSpace(true)
          .build();

      Iterator<Hecho> iterator = csvToBean.iterator();
      List<Hecho> listaHechos = new ArrayList<>();

      while (iterator.hasNext()) {
        Hecho hechoLeido = iterator.next();
        listaHechos.add(hechoLeido);
      }
      return listaHechos;

    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public List<Hecho> obtenerHechos() {
    return this.hechosLocales;
  }

  public String getNombreArchivo() {
    return this.rutaArchivo;
  }
}