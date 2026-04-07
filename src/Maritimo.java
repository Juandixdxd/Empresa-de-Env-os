public class Maritimo extends Envio {

    // Tarifa (Marítimo / Fluvial): 800 por Km, recargo 1000 por Kg
    public Maritimo(String cliente, String codigo, double peso, double distancia) {
        super(cliente, codigo, peso, distancia);
    }

    @Override
    public double calcularTarifa() {
        return (getDistancia() * 800) + (getPeso() * 1000);
    }
}
