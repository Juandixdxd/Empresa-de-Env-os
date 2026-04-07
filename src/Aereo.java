public class Aereo extends Envio {

    // Tarifa: 5000 por Km, recargo 4000 por Kg
    public Aereo(String cliente, String codigo, double peso, double distancia) {
        super(cliente, codigo, peso, distancia);
    }

    @Override
    public double calcularTarifa() {
        return (getDistancia() * 5000) + (getPeso() * 4000);
    }
}
