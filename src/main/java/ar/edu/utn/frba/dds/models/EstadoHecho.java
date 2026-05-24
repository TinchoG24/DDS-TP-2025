package ar.edu.utn.frba.dds.models;

/**
 * Representa el estado de un hecho en el sistema.
 */
public enum EstadoHecho {
  PENDIENTE,
  APROBADO,
  RECHAZADO,
  CON_CAMBIOS,
  EN_REVISION,
  ELIMINADO
  // Se pueden agregar más estados según sea necesario para ayudarnos a gestionar los hechos
  // Logica de ahora las solicitudes tienen un estado y los hechos tienen un estado tambien
  // Una posibilidad podria ser UNIFICAR los estados en un solo enum
}
