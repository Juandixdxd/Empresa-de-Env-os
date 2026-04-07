public abstract class Envio {

    private String cliente;
    private String codigo;
    private double peso;      // en Kg
    private double distancia; // en Km

    public Envio(String cliente, String codigo, double peso, double distancia) {
        this.cliente = cliente;
        this.codigo = codigo;
        this.peso = peso;
        this.distancia = distancia;
    }

    // Getters públicos
    public String getCliente() {
        return cliente;
    }

    public String getCodigo() {
        return codigo;
    }

    public double getPeso() {
        return peso;
    }

    public double getDistancia() {
        return distancia;
    }

    // Método abstracto que implementan las subclases
    public abstract double calcularTarifa();

    // Conveniencia: costo del envío (mismo valor que calcularTarifa)
    public double getCosto() {
        return calcularTarifa();
    }
}
