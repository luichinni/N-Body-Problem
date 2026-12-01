package dev.lordvi.simulador.entidades;

public class Cuerpo {
    public static final double G = 6.67430e-11;
    // Parámetro de suavizado (Plummer softening) para evitar singularidades cuando r -> 0
    public static final double SOFTENING = 5.0;
    private static final double SOFTENING_SQ = SOFTENING * SOFTENING;

    private double masa;
    private Vector2 velocidad;
    private Vector2 aceleracion;
    private Vector2 fuerza;
    private Vector2 posicion;
    private int id = -1;

    public Cuerpo(double x, double y, double masa, Vector2 velocidad, Vector2 aceleracion) {
        this.posicion = new Vector2(x, y);
        this.masa = masa; // en kg
        this.velocidad = velocidad; // en m/s
        this.aceleracion = aceleracion; // en m/s^2
        this.fuerza = new Vector2(0, 0);
    }

    public Cuerpo(double x, double y, double masa) {
        this(x, y, masa, new Vector2(0, 0), new Vector2(0, 0));
    }

    public Cuerpo clonar() {
        Cuerpo nC = new Cuerpo(
                this.posicion.x,
                this.posicion.y,
                this.masa,
                this.velocidad.copy(),
                this.aceleracion.copy()
        );
        nC.fuerza = this.fuerza.copy();
        nC.id = this.id;
        return nC;
    }

    public boolean mismaPosicion(Cuerpo otro) {
        final double EPSILON = 1e-9;
        return Math.abs(this.getPosicion().x - otro.getPosicion().x) < EPSILON &&
                Math.abs(this.getPosicion().y - otro.getPosicion().y) < EPSILON;
    }

    public double getDistancia(Cuerpo otro){
        return this.getPosicion().distancia(otro.getPosicion());
    }

    // Operaciones necesarias
    public Vector2 fuerzaEntre(Cuerpo otro) {
        // F-> = G * (m1 * m2) / (|r->|^2 + eps^2)^(3/2) * r->
        // Vector que apunta desde this hacia otro (fuerza atractiva sobre this debida a otro)
        Vector2 r = otro.posicion.sub(this.posicion);
        double distSq = r.longitudCuadrada() + SOFTENING_SQ;
        double invDist3 = 1.0 / (distSq * Math.sqrt(distSq));
        return r.mul(G * this.masa * otro.masa * invDist3);
    }

    public void addFuerza(Vector2 newFuerza) {
        // F-> = f1-> + f2-> + ...
        this.fuerza = this.fuerza.add(newFuerza);
    }

    public void calcularAceleracion() {
        // a-> = F-> / m
        if (this.masa <= 0) {
            this.aceleracion = new Vector2(0, 0);
            return;
        }
        this.aceleracion = this.fuerza.div(this.masa);
    }

    public void calcularVelocidad(double delta) {
        // v_act-> = v_ant-> + a-> * dt
        this.velocidad = this.velocidad.add(this.aceleracion.mul(delta));
    }

    public void calcularPosicion(double delta) {
        // p_act-> = p_ant-> + v_act-> * dt
        this.posicion = this.posicion.add(this.velocidad.mul(delta));
    }

    // Getters y Setters por las dudas
    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setVelocidad(Vector2 velocidad) {
        this.velocidad = velocidad;
    }

    public Vector2 getVelocidad() {
        return velocidad;
    }

    public void setAceleracion(Vector2 aceleracion) {
        this.aceleracion = aceleracion;
    }

    public Vector2 getAceleracion() {
        return aceleracion;
    }

    public void setFuerza(Vector2 fuerza) {
        this.fuerza = fuerza;
    }

    public Vector2 getFuerza() {
        return fuerza;
    }

    public void setPosicion(Vector2 posicion) {
        this.posicion = posicion;
    }

    public Vector2 getPosicion() {
        return posicion;
    }

    public double getMasa() {
        return masa;
    }

    public void setMasa(double masa) {
        this.masa = masa;
    }
}
