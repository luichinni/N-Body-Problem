package dev.lordvi;

import com.formdev.flatlaf.intellijthemes.FlatDraculaIJTheme;
import dev.lordvi.UI.VistaPrincipal;

public class Main {
    public static void main(String[] args) {
        FlatDraculaIJTheme.setup(); // para el estilo
        VistaPrincipal vp = new VistaPrincipal();
    }
}