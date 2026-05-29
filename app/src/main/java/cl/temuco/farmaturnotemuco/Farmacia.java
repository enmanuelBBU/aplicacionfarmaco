package cl.temuco.farmaturnotemuco;

/**
 * Modelo de datos para representar una Farmacia de Turno.
 */
public class Farmacia {
    private String id;
    private String nombre;
    private String comuna;
    private String direccion;
    private String horaApertura;
    private String horaCierre;
    private String telefono;
    private String latitud;
    private String longitud;

    public Farmacia() {
    }

    public Farmacia(String id, String nombre, String comuna, String direccion, 
                    String horaApertura, String horaCierre, String telefono, 
                    String latitud, String longitud) {
        this.id = id;
        this.nombre = nombre;
        this.comuna = comuna;
        this.direccion = direccion;
        this.horaApertura = horaApertura;
        this.horaCierre = horaCierre;
        this.telefono = telefono;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public String getId() {
        return id != null ? id : "";
    }

    public String getNombre() {
        return nombre != null ? nombre : "";
    }

    public String getComuna() {
        return comuna != null ? comuna : "";
    }

    public String getDireccion() {
        return direccion != null ? direccion : "";
    }

    public String getHoraApertura() {
        return horaApertura != null ? horaApertura : "";
    }

    public String getHoraCierre() {
        return horaCierre != null ? horaCierre : "";
    }

    public String getTelefono() {
        return telefono != null ? telefono : "";
    }

    public String getLatitud() {
        return latitud != null ? latitud : "";
    }

    public String getLongitud() {
        return longitud != null ? longitud : "";
    }
}
