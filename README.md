# Simulador del Problema de los N Cuerpos Gravitacionales

[![Open In Colab](https://colab.research.google.com/assets/colab-badge.svg)](https://colab.research.google.com/github/luichinni/N-Body-Problem/blob/main/NBody_Colab_Live_Preview.ipynb)

Simulador concurrente en **Java** para el **Problema de los N Cuerpos Gravitacionales** en 2D, desarrollado para la materia *Programación Concurrente (SI301)*.

## Resumen del proyecto

El proyecto modela la interacción gravitatoria mutua entre $N$ cuerpos en el plano mediante integración **Euler Semi-Implícito** y evalúa estrategias de paralelización basadas en memoria compartida (*Método Directo* $O(N^2)$ aprovechando la simetría de acción y reacción $\vec{F}_{i,j} = -\vec{F}_{j,i}$):

- **Método Directo por Bloques** (`MDxBloques` / `MDBloqueWorker`): reparte rangos contiguos de cuerpos entre los $P$ hilos.
- **Método Directo por Franjas** (`MDxFranjas` / `MDFranjaWorker`): asigna cuerpos de forma intercalada (`id + p * k`) para balancear la carga sobre la matriz triangular de fuerzas.

Incluye:
- **Interfaz gráfica en Java Swing** (`FlatLaf` + `XChart`) para configurar parámetros, importar/exportar escenarios en CSV, visualizar las órbitas en tiempo real y registrar tiempos, **SpeedUp** y **Eficiencia**.
- **Ejecutor headless** (`BenchmarkCLI`) sin dependencias de Swing para correr benchmarks reproducibles y exportar trayectorias a CSV.
- **Live Preview en Google Colab** ([NBody_Colab_Live_Preview.ipynb](NBody_Colab_Live_Preview.ipynb)) que compila y ejecuta el mismo motor concurrente en Java, anima las órbitas y grafica las métricas de rendimiento.

## Documentación e Informe

- **Informe original:** [InformeConcurrente-Macias.pdf](InformeConcurrente-Macias.pdf)
- **Anexo (revisión, mejoras y evaluación en Google Colab):** [Anexo_InformeConcurrente-Macias.pdf](Anexo_InformeConcurrente-Macias.pdf)
- **Live Preview interactivo (Java + Colab):** [Abrir en Google Colab](https://colab.research.google.com/github/luichinni/N-Body-Problem/blob/main/NBody_Colab_Live_Preview.ipynb)

## Ejecución rápida (CLI headless)

```bash
cd nbody-simulator
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main/java/dev/lordvi/simulador -name "*.java") src/main/java/dev/lordvi/BenchmarkCLI.java

# Benchmark comparativo Bloques vs Franjas
java -cp out dev.lordvi.BenchmarkCLI --mode benchmark --algo both --bodies 1000 --steps 50 --dt 10 --threads 1,2,4,8 --out metricas.csv

# Exportar trayectorias para visualización
java -cp out dev.lordvi.BenchmarkCLI --mode trajectory --algo franjas --bodies 100 --steps 200 --dt 10 --threads 4 --out trayectorias.csv
```
