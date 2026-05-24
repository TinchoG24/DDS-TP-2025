package ar.edu.utn.frba.dds.models;

public enum OrigenHecho {
  REGISTRADO {
    @Override
    public Boolean puedeEditar() {
      return true;
    }
  },
  ANONIMO {
    @Override
    public Boolean puedeEditar() {
      return false;
    }
  },
  DESCONOCIDO {
    @Override
    public Boolean puedeEditar() {
      return false;
    }
  },
  CSV {
    @Override
    public Boolean puedeEditar() {
      return false;
    }
  },
  PROXY {
    @Override
    public Boolean puedeEditar() {
      return false;
    }
  };
  public abstract Boolean puedeEditar();
}
