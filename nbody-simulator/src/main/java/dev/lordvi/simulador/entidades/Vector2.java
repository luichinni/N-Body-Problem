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

    public double longitud() {
        return Math.sqrt(Math.pow(this.x, 2) + Math.pow(this.y, 2));
    }

    public double distancia(Vector2 otro) {
        return Math.sqrt(Math.pow(x-otro.x,2)+Math.pow(y-otro.y,2));
    }
}
