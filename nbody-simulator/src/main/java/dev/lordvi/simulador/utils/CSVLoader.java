package dev.lordvi.simulador.utils;

import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.entidades.Vector2;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVLoader {

    /**
     * Leo un CSV con formato:
     * x,y,m,vx,vy,ax,ay
     * y devuelvo un array de Cuerpos
     */
    public static Cuerpo[] cargarCuerpos(String rutaArchivo) throws IOException {
        List<Cuerpo> lista = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;

            // Saltar encabezado
            br.readLine();

            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] partes = linea.split(",");

                double x  = Double.parseDouble(partes[0]);
                double y  = Double.parseDouble(partes[1]);
                double m  = Double.parseDouble(partes[2]);
                double vx = Double.parseDouble(partes[3]);
                double vy = Double.parseDouble(partes[4]);
                double ax = Double.parseDouble(partes[5]);
                double ay = Double.parseDouble(partes[6]);

                lista.add(
                        new Cuerpo(
                                x,
                                y,
                                m,
                                new Vector2(vx, vy),
                                new Vector2(ax, ay)
                        )
                );
            }
        }

        return lista.toArray(new Cuerpo[0]);
    }

    /**
     * Exporto un array de Cuerpo a CSV.
     * Creo o sobrescribe el archivo segun corresponda.
     */
    public static void exportarCuerpos(String rutaArchivo, Cuerpo[] cuerpos) throws IOException {

        if (!rutaArchivo.toLowerCase().endsWith(".csv")){
            rutaArchivo += ".csv";
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaArchivo))) {

            // Encabezado
            bw.write("x,y,m,vx,vy,ax,ay");
            bw.newLine();

            for (Cuerpo c : cuerpos) {

                bw.write(
                        c.getPosicion().x + "," +
                                c.getPosicion().y + "," +
                                c.getMasa() + "," +
                                c.getVelocidad().x + "," +
                                c.getVelocidad().y + "," +
                                c.getAceleracion().x + "," +
                                c.getAceleracion().y
                );

                bw.newLine();
            }
        }
    }
}