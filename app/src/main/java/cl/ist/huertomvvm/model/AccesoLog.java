package cl.ist.huertomvvm.model;

public class AccesoLog {
    private String uid;
    private String nombre;
    private boolean autorizado;
    private String timestamp;
    private boolean ledVerde;  // GPIO 32
    private boolean ledRojo;   // GPIO 16

    public AccesoLog() {}

    public String getUid() { return uid; }
    public String getNombre() { return nombre; }
    public boolean isAutorizado() { return autorizado; }
    public String getTimestamp() { return timestamp; }
    public boolean isLedVerde() { return ledVerde; }
    public boolean isLedRojo() { return ledRojo; }

    public void setUid(String v) { uid = v; }
    public void setNombre(String v) { nombre = v; }
    public void setAutorizado(boolean v) {
        autorizado = v;
        // LEDs se derivan del estado de autorización
        ledVerde = v;
        ledRojo = !v;
    }
    public void setTimestamp(String v) { timestamp = v; }
    public void setLedVerde(boolean v) { ledVerde = v; }
    public void setLedRojo(boolean v) { ledRojo = v; }
}
