package dev.lordvi.simulador.entidades;

public class Vector2 {
    public double x;
    public double y;

    public Vector2(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Vector2 add(Vector2 otro) {
        return new Vector2(this.x + otro.x, this.y + otro.y);
    }

    public Vector2 sub(Vector2 otro) {
        return new Vector2(this.x - otro.x, this.y - otro.y);
    }

    public Vector2 mul(double escalar) {
        return new Vector2(this.x * escalar, this.y * escalar);
    }

    public Vector2 div(double escalar) {
        return new Vector2(this.x / escalar, this.y / escalar);
    }

    public Vector2 neg() {
        return new Vector2(-this.x, -this.y);
    }

    public Vector2 copy() {
        return new Vector2(this.x, this.y);
    }

    public double longitudCuadrada() {
        return this.x * this.x + this.y * this.y;
    }

    public double longitud() {
        return Math.sqrt(longitudCuadrada());
    }

    public double distancia(Vector2 otro) {
        double dx = this.x - otro.x;
        double dy = this.y - otro.y;
        return Math.sqrt(dx * dx + dy * dy);
    }
}
