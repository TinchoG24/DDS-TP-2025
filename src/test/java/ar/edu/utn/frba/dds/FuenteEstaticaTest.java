package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.exceptions.DirectorioInvalidoException;
import ar.edu.utn.frba.dds.models.Hecho;
import ar.edu.utn.frba.dds.models.lecturacsv.FactoryDesastresNaturales;
import ar.edu.utn.frba.dds.models.lecturacsv.FactoryIncendios;
import ar.edu.utn.frba.dds.models.lecturacsv.FactoryViales;
import ar.edu.utn.frba.dds.models.lecturacsv.LectorCsv;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.Iterator;
import static org.junit.jupiter.api.Assertions.*;

public class FuenteEstaticaTest {
  static final String rutaLectura = "./src/test/java/ar/edu/utn/frba/dds/csvFiles/antes/";
  static final String rutaCorrecto = "./src/test/java/ar/edu/utn/frba/dds/csvFiles/correctos/";
  static final String rutaFinal = "./src/test/java/ar/edu/utn/frba/dds/csvFiles/finales/";

  @BeforeAll
  static void setUp() {
    try {
      Path dir = Paths.get(rutaFinal);

      if (!Files.exists(dir) || !Files.isDirectory(dir)) {
        System.out.println("El directorio no existe o no es válido");
        return;
      }

      Files.walk(dir)
          .sorted(Comparator.reverseOrder())
          .filter(p -> !p.equals(dir))
          .forEach(p -> {
            try {
              Files.delete(p);
            } catch (IOException e) {
              throw new RuntimeException("No se pudo borrar: " + p, e);
            }
          });

    } catch (IOException e) {
      throw new RuntimeException("Error borrando contenido del directorio", e);
    }
  }

  @Test
  @DisplayName("Mandar a un lector con una direccion invalida arroja excepcion")
  void MandarUnArchivoDeRutaInvalidaArrojaExcepcion() {
    assertThrows(DirectorioInvalidoException.class, () -> {
      LectorCsv lector = new LectorCsv(new FactoryViales(),"");
      lector.changeFormatCsv();});
  }

  @Test
  @DisplayName("El programa puede configurar los tipos viales")
  void ArchivoCsvViales() {
    String name = "VialesTest.csv";

    LectorCsv lector = new LectorCsv(new FactoryViales(), rutaLectura + name);

    lector.setDirectorio(rutaFinal);

    lector.changeFormatCsv();

    try {
      Reader readerActual = new FileReader(rutaFinal + name);
      Reader readerShould = new FileReader(rutaCorrecto + name);

      CsvToBean<Hecho> csvToBeanActual = new CsvToBeanBuilder<Hecho>(readerActual)
          .withType(Hecho.class)
          .withSeparator(';')
          .withIgnoreLeadingWhiteSpace(true)
          .build();

      CsvToBean<Hecho> csvToBeanShould = new CsvToBeanBuilder<Hecho>(readerShould)
          .withType(Hecho.class)
          .withSeparator(';')
          .withIgnoreLeadingWhiteSpace(true)
          .build();

      Iterator<Hecho> iteratorActual = csvToBeanActual.iterator();

      Iterator<Hecho> iteratorShould = csvToBeanShould.iterator();

      Hecho hechoActual;
      Hecho hechoShould;

      while (iteratorActual.hasNext() && iteratorShould.hasNext()) {
        hechoActual = iteratorActual.next();
        hechoShould = iteratorShould.next();

        assertEqualsBeans(hechoShould, hechoActual);
      }

      readerActual.close();
      readerShould.close();


    } catch (Exception e) {

      e.printStackTrace();
      fail("Exception during test: " + e.getClass().getSimpleName() + " - " + e.getMessage());
    }
  }

  @Test
  @DisplayName("El programa puede configurar los tipos Desastres Naturales")
  void ArchivoCsvDesastres() {
    String name = "DesastresTest.csv";

    LectorCsv lector = new LectorCsv(new FactoryDesastresNaturales(), rutaLectura + name);

    lector.setDirectorio(rutaFinal);

    lector.changeFormatCsv();

    try {
      Reader readerActual = new FileReader(rutaFinal + name);
      Reader readerShould = new FileReader(rutaCorrecto + name);

      CsvToBean<Hecho> csvToBeanActual = new CsvToBeanBuilder<Hecho>(readerActual)
          .withType(Hecho.class)
          .withSeparator(';')
          .withIgnoreLeadingWhiteSpace(true)
          .build();

      CsvToBean<Hecho> csvToBeanShould = new CsvToBeanBuilder<Hecho>(readerShould)
          .withType(Hecho.class)
          .withSeparator(';')
          .withIgnoreLeadingWhiteSpace(true)
          .build();

      Iterator<Hecho> iteratorActual = csvToBeanActual.iterator();

      Iterator<Hecho> iteratorShould = csvToBeanShould.iterator();

      Hecho hechoActual;
      Hecho hechoShould;

      while (iteratorActual.hasNext() && iteratorShould.hasNext()) {
        hechoActual = iteratorActual.next();
        hechoShould = iteratorShould.next();

        assertEqualsBeans(hechoShould, hechoActual);
      }

      readerActual.close();
      readerShould.close();
    } catch (Exception e) {
      e.printStackTrace();
      fail();
    }
  }

  @Test
  @DisplayName("El programa puede configurar los tipos Incendios")
  void ArchivoCsvIncendios() {
    String name = "IncendiosTest.csv";

    LectorCsv lector = new LectorCsv(new FactoryIncendios(),rutaLectura + name);

    lector.setDirectorio(rutaFinal);

    lector.changeFormatCsv();

    try {
      Reader readerActual = new FileReader(rutaFinal + name);
      Reader readerShould = new FileReader(rutaCorrecto + name);

      CsvToBean<Hecho> csvToBeanActual = new CsvToBeanBuilder<Hecho>(readerActual)
          .withType(Hecho.class)
          .withSeparator(';')
          .withIgnoreLeadingWhiteSpace(true)
          .build();

      CsvToBean<Hecho> csvToBeanShould = new CsvToBeanBuilder<Hecho>(readerShould)
          .withType(Hecho.class)
          .withSeparator(';')
          .withIgnoreLeadingWhiteSpace(true)
          .build();

      Iterator<Hecho> iteratorActual = csvToBeanActual.iterator();

      Iterator<Hecho> iteratorShould = csvToBeanShould.iterator();

      Hecho hechoActual;
      Hecho hechoShould;

      while (iteratorActual.hasNext() && iteratorShould.hasNext()) {
        hechoActual = iteratorActual.next();
        hechoShould = iteratorShould.next();

        assertEqualsBeans(hechoShould, hechoActual);
      }

      readerActual.close();
      readerShould.close();
    } catch (Exception e) {
      e.printStackTrace();
      fail();
    }
  }

  private void assertEqualsBeans(Hecho should, Hecho actual){
    assertEquals(should.getLatitud(), actual.getLatitud());
    assertEquals(should.getFecha(), actual.getFecha());
    assertEquals(should.getCategoria(), actual.getCategoria());
    assertEquals(should.getLongitud(), actual.getLongitud());
    assertEquals(should.getDescripcion(), actual.getDescripcion());
    assertEquals(should.getTitulo(), actual.getTitulo());
  }
}
