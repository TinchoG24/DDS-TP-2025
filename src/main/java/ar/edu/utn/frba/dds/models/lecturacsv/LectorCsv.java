package ar.edu.utn.frba.dds.models.lecturacsv;

import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.exceptions.CsvNormalizacionException;
import ar.edu.utn.frba.dds.exceptions.DirectorioInvalidoException;
import ar.edu.utn.frba.dds.models.OrigenHecho;
import com.opencsv.CSVWriter;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import com.opencsv.exceptions.CsvDataTypeMismatchException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;

/** JavaDoc. */
public class LectorCsv {

  //Fijarse donde dejar el directorio de archivos csv
  public static String directorio = "./src/";
  public final CsvFactory tipoFactory;
  public final String sourceFile;

  public LectorCsv(CsvFactory tipoFactory, String sourceFile) {
    this.tipoFactory = tipoFactory;
    this.sourceFile = sourceFile;
  }

  public String getDirectorio() {
    return directorio;
  }

  public void setDirectorio(String directorio) {
    LectorCsv.directorio = directorio;
  }

  public String changeFormatCsv() {
    Integer ignored = 0;

    File archivo = new File(this.sourceFile);

    try (
        Reader reader = new InputStreamReader(new FileInputStream(archivo),
            StandardCharsets.UTF_8);
        Writer writer = new OutputStreamWriter(
            new FileOutputStream(this.getDirectorio() + archivo.getName()),
            StandardCharsets.UTF_8)
    ) {

      Iterator<?> iterator = tipoFactory.crearLectura(reader);

      StatefulBeanToCsv<Hecho> beanToCsv = new StatefulBeanToCsvBuilder<Hecho>(writer)
          .withSeparator(';')
          .withQuotechar(CSVWriter.NO_QUOTE_CHARACTER)
          .build();

      while (iterator.hasNext()) {
        CsvFactory<?> hechoLeido = (CsvFactory<?>) iterator.next();
        try {
          hechoLeido.verificarIntegridad();
        } catch (CsvNormalizacionException e2) {
          e2.printStackTrace();
          ignored++;
          continue;
        }

        Hecho hechoFormateado = hechoLeido.formatearHecho();
        hechoFormateado.setOrigen(OrigenHecho.CSV);
        beanToCsv.write(hechoFormateado);
        writer.flush();
      }

      return this.getDirectorio() + archivo.getName();
    } catch (Exception e) {
      e.printStackTrace();
      throw new DirectorioInvalidoException(e.getMessage());
    }
  }
}
