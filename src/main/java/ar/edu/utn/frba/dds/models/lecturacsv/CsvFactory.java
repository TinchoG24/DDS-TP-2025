package ar.edu.utn.frba.dds.models.lecturacsv;

import ar.edu.utn.frba.dds.models.Hecho;
import java.io.Reader;
import java.util.Iterator;

abstract class CsvFactory<E> {

  abstract Hecho formatearHecho();

  abstract Iterator<E> crearLectura(Reader reader);

  abstract void verificarIntegridad();
}
