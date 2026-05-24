# Paint MVC — GUI-Swing + SGBDR + SVG

Aplicación de dibujo vectorial en Java implementada con el patrón **Modelo-Vista-Controlador**.  
Permite dibujar figuras planas sobre un lienzo, persistirlas en una base de datos relacional MariaDB y exportarlas a formato SVG.

---

## Características

- Dibujo interactivo de **puntos, rectas, circunferencias, polígonos regulares e irregulares**
- Selección de **color de línea y relleno** mediante selector de color
- Polígonos regulares con número de lados configurable via **slider** (sin teclado)
- Detección de **cruces de lados** en polígonos irregulares en tiempo real
- **Guardado y carga** de dibujos desde base de datos MariaDB
- **Exportación a SVG** de cualquier dibujo guardado, respetando el orden de capas (z-order)

---

## Tecnologías

| Elemento | Detalle |
|---|---|
| Lenguaje | Java 24 |
| GUI | Swing (JFrame, JPanel, JColorChooser, JSlider) |
| Base de datos | MariaDB — BD `Paint` |
| Acceso a datos | JDBC (`mariadb-java-client`) |
| Build | Apache Ant (NetBeans 27) |
| Patrón | MVC |

---

## Estructura del proyecto

```
src/paint/
├── Paint.java                  # Punto de entrada
├── figuras/
│   ├── Figura.java             # Clase abstracta base
│   ├── PuntoFigura.java
│   ├── Recta.java
│   ├── Circunferencia.java
│   ├── PoligonoRegular.java
│   └── PoligonoIrregular.java
├── modelo/
│   └── Modelo.java             # JDBC + CRUD sobre BD Paint
├── vista/
│   ├── VistaMain.java          # JFrame principal
│   └── LienzoPanel.java        # Canvas de dibujo
├── controlador/
│   └── Controlador.java        # MouseListener + lógica de herramientas
└── svg/
    └── ExportadorSVG.java      # Generador de ficheros .svg
```

---

## Esquema de base de datos

```
dibujos    (id PK, nombre, fecha)
    │
    └── figuras (id PK, dibujo_id FK, tipo, orden_z, color_linea, color_relleno,
    │            con_relleno, num_lados, radio, angulo_inicial)
    │               │
    │               └── puntos (id PK, figura_id FK, orden, x, y)
```

La base de datos y las tablas se crean automáticamente al primer arranque.

---

## Requisitos previos

- **Java 24+**
- **MariaDB** corriendo en `localhost:3306`
  - Usuario: `root`
  - La BD `Paint` se crea sola al arrancar
- **Driver JDBC**: `mariadb-java-client.jar` añadido al classpath del proyecto

---

## Ejecución

Desde NetBeans 27: **F6** (Run Project).  
Desde línea de comandos:
```bash
ant clean build
java -cp dist/paint.jar:libs/mariadb-java-client.jar paint.Paint
```

---

## Cómo usar

| Herramienta | Clic 1 | Clic 2 | Extra |
|---|---|---|---|
| Punto | Coloca el punto | — | — |
| Recta | Origen | Destino | — |
| Circunferencia | Centro | Punto en la circunferencia | — |
| Polígono regular | Centro | Primer vértice | Slider para nº lados |
| Polígono irregular | Añade vértice | ... | **Clic derecho** cierra el polígono |

- **Guardar**: escribe un nombre y pulsa *Guardar en BD*
- **Cargar / Borrar**: selecciona un dibujo de la lista derecha
- **Exportar SVG**: selecciona un dibujo de la lista y pulsa *Exportar SVG*
