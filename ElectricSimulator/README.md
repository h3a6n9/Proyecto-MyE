# ⚡ Simulador de Cargas Eléctricas

Aplicación de escritorio en **Java + Swing** para simular sistemas de cargas eléctricas puntuales en **1D y 2D**.

---

## Alumno

- Martínez Ugalde Cassiel
- Asignatura: Mecánica y Electromagnetismo
- Carrera: Ingeniería en Sistemas Computacionales

---

## Descripción

El simulador permite:

- Definir cargas eléctricas puntuales con valor, signo y posición.
- Operar en **1D** (eje X) con al menos 2 cargas.
- Operar en **2D** (plano XY) con al menos 3 cargas.
- Calcular la **fuerza eléctrica** entre pares de cargas (Ley de Coulomb).
- Calcular la **fuerza neta** sobre una carga seleccionada (principio de superposición).
- Calcular el **campo eléctrico** en puntos arbitrarios definidos por el usuario.
- Visualizar cargas, vectores de fuerza y campo eléctrico.
- Validar todas las entradas numéricas y condiciones de singularidad.

---

## Lenguaje y librerías

| Elemento | Detalle |
|----------|---------|
| Lenguaje | Java 11+ |
| GUI | Java Swing (incluido en el JDK, sin dependencias externas) |
| Gráficos | Java2D (Graphics2D, parte del JDK) |
| Build | Compilación manual con `javac` |

No se utilizan librerías de terceros.

---

## Requisitos

- **Java JDK 11 o superior** instalado.
- Verificar instalación: `java -version` y `javac -version`

---

## Instrucciones de instalación y ejecución

### En Linux / macOS

```bash
# Clonar o descomprimir el proyecto
cd ElectricSimulator

# Dar permisos y ejecutar
chmod +x run.sh
./run.sh
```

### En Windows

```bat
REM Abrir CMD en la carpeta del proyecto
run.bat
```

### Compilación manual (cualquier sistema)

```bash
mkdir out

javac -d out src/simulator/Main.java \
             src/simulator/model/*.java \
             src/simulator/physics/*.java \
             src/simulator/visualization/*.java \
             src/simulator/ui/*.java

java -cp out simulator.Main
```

---

## Estructura del proyecto

```
ElectricSimulator/
├── src/
│   └── simulator/
│       ├── Main.java                        # Punto de entrada
│       ├── model/
│       │   ├── Charge.java                  # Modelo de carga puntual
│       │   └── Vector2D.java                # Vector 2D auxiliar
│       ├── physics/
│       │   └── PhysicsEngine.java           # Ley de Coulomb, superposición, campo E
│       ├── ui/
│       │   ├── MainWindow.java              # Ventana principal con pestañas
│       │   ├── Tab1D.java                   # Pestaña simulación 1D
│       │   ├── Tab2D.java                   # Pestaña simulación 2D
│       │   └── ResultsPanel.java            # Panel de resultados numéricos
│       └── visualization/
│           ├── Panel1D.java                 # Visualización gráfica 1D
│           └── Panel2D.java                 # Visualización gráfica 2D
├── out/                                     # Clases compiladas (generado al compilar)
├── run.sh                                   # Script Unix/Mac
├── run.bat                                  # Script Windows
└── README.md
```

---

## Ejemplos de uso (casos de prueba)

### Caso 1 — 1D (dos cargas opuestas)

| Carga | Valor | Posición x |
|-------|-------|------------|
| q1    | +1×10⁻⁶ C | 0.0 m |
| q2    | −1×10⁻⁶ C | 0.5 m |

Resultado esperado: fuerzas de atracción, magnitud ≈ 0.03596 N.

### Caso 2 — 2D (tres cargas)

| Carga | Valor | Posición |
|-------|-------|----------|
| q1    | +2×10⁻⁶ C | (0, 0) |
| q2    | −1×10⁻⁶ C | (1, 0) |
| q3    | +1×10⁻⁶ C | (0, 1) |

Analizar fuerza neta sobre q1.

### Caso 3 — Campo eléctrico

Con las mismas cargas del caso 2, calcular E en los puntos:

- P1 = (2.0, 0.0) m
- P2 = (0.0, 2.0) m
- P3 = (1.0, 1.0) m

---

## Cálculos implementados

### Ley de Coulomb

```
F = k · |q₁ · q₂| / r²
k = 8.99 × 10⁹ N·m²/C²
```

### Componentes en 2D

```
Fx = F · cos(θ)
Fy = F · sin(θ)
θ = atan2(Δy, Δx)
```

### Fuerza neta (superposición)

```
F_neta = Σ Fᵢ   (suma vectorial de todas las fuerzas)
```

### Campo eléctrico

```
E = k · |q| / r²    (magnitud)
E_total = Σ Eᵢ      (superposición vectorial)
F = q · E           (relación fuerza-campo)
```

---

## Visualizaciones

- **1D**: Eje X con cargas coloreadas (rojo = positiva, azul = negativa), flecha de fuerza neta.
- **2D**: Plano cartesiano con cuadrícula, vectores de fuerza individuales (amarillo), fuerza neta (verde), y campo eléctrico en puntos (violeta).
- Diferenciación clara de cargas positivas y negativas mediante color y símbolo (+/−).

---

## Validaciones

- Entradas no numéricas → mensaje de error.
- Dos cargas en la misma posición → advertencia.
- Punto de campo coincide con posición de carga → advertencia (división entre cero).
- No se calcula fuerza de una carga sobre sí misma.
