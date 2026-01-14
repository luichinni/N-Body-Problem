package dev.lordvi;

import com.formdev.flatlaf.intellijthemes.FlatDraculaIJTheme;
import dev.lordvi.estrategias.MetodoDirecto;
import dev.lordvi.simulador.Simulador;
import dev.lordvi.ventanas.VistaPrincipal;
import org.knowm.xchart.QuickChart;
import org.knowm.xchart.XYChart;

public class Main {
    public static void main(String[] args){
        FlatDraculaIJTheme.setup(); // para el estilo

        int cantCuerpos = 16;

        Simulador s = Simulador.getInstance();
        //s.generateRandomBodies(cantCuerpos);
//        s.setBodies(new Cuerpo[]{
//                new Cuerpo(0,0,1),
//                new Cuerpo(0,10,1),
//                new Cuerpo(100000000,0,1),
//                new Cuerpo(100000000,10,1),
//                new Cuerpo(2813471,10,1),
//                new Cuerpo(546903,10,1),
//                new Cuerpo(2389042,10,1),
//                new Cuerpo(9205342,10,1),
//                new Cuerpo(12400,10,1),
//                new Cuerpo(100235235,10,1),
//                new Cuerpo(234235,10,1),
//                new Cuerpo(34253235,10,1),
//        });
        s.setCantMaxProcesos(4);

        s.setAlgoritmo(new MetodoDirecto());

        double[] xData = new double[]{1.0, 2.0, 4.0, 8, 16};
        double[] yData = new double[]{350, 200, 195, 190, 188};

// Create Chart
        XYChart chart = QuickChart.getChart("Sample Chart", "X", "Y", "y(x)", xData, yData);

// Show it
        //new SwingWrapper<>(chart).displayChart();

// Save it
//        try {
//            BitmapEncoder.saveBitmap(chart, "./Sample_Chart", BitmapEncoder.BitmapFormat.PNG);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }

        VistaPrincipal vp = new VistaPrincipal(s);
        //vp.setVisible(true);

    }

    /*
    public static void asd(String[] args) {
        // Cantidad de pasos = duracion / tamPasos
        int duracion = 100; // En segundos
        int tamPaso = 10; // En segundos
        int minP = 1;
        int maxP = 5000;
        // sistema solar
        Cuerpo[] cuerpos = {
                new Cuerpo(0, 0, 1.989e30, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(57.909e6 * 10e3 *//*metros*//*, 0, 3.302e23, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(108.208e6 * 10e3 *//*metros*//*, 0, 4.8690e24, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(149.597e6 * 10e3 *//*metros*//*, 0, 5.9742e24, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(227.936e6 * 10e3 *//*metros*//*, 0, 6.4191e23, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(778.412e6 * 10e3 *//*metros*//*, 0, 1.8987e27, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(1.426e9 * 10e3 *//*metros*//*, 0, 5.6851e26, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(2.870e9 * 10e3 *//*metros*//*, 0, 8.6849e25, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(4.498e9 * 10e3 *//*metros*//*, 0, 1.0244e26, new Vector2(1, 1), new Vector2(1, 1)),
        };
        ArrayList<Cuerpo> cuerps = new ArrayList<>();
        for (int i = 0; i < 5000; i++) {
            cuerps.add(new Cuerpo(Math.random()*1000, Math.random()*1000, Math.random()*1000, new Vector2(Math.random()*10, Math.random()*10), new Vector2(Math.random()*10, Math.random()*10)));
        }
        cuerpos = cuerps.toArray(new Cuerpo[cuerps.size()]);

        MetodoDirecto md = new MetodoDirecto(duracion, tamPaso, minP, maxP);
        List<double[]> rta = null;
        try {
            rta = md.Ejecutar(cuerpos);
            System.out.println("P\t|\tTiempo (ms)");
            for (double[] res : rta) {
                System.out.println((int)res[0] + "\t|\t" + res[1]);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }*/
}