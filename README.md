# ThreadMatrixGame

Simulación concurrente en Java donde **Neo** debe alcanzar un teléfono mientras escapa de los **Agentes** que lo persiguen. Cada actor es un hilo independiente que toma decisiones autónomas en cada paso.

---

## Manejo de Hilos

### ¿Por qué `implements Runnable` y no `extends Thread`?

`Actor` ya extiende `Figure`, y Java no permite herencia múltiple. La solución es implementar `Runnable` y envolver cada instancia en un `Thread`:

```java
public abstract class Actor extends Figure implements Runnable { ... }
```

En `GameFrame.startSimulation()` se crea un hilo daemon por cada actor:

```java
Thread t = new Thread(actor);
t.setDaemon(true); // el hilo muere automáticamente al cerrar la ventana
t.start();
```

### Ciclo de vida del hilo

Cada actor sigue el mismo patrón en su método `run()`:

```
while (isRunning()) {
    Thread.sleep(300);   // cadencia de movimiento
    calcularSiguientePaso();
    moveTo(col, row);
    verificarCondicionDePartida();
}
```

El flag `volatile boolean running` controla la parada manual (botón Detener).  
`isRunning()` combina ese flag con el estado global del juego:

```java
protected boolean isRunning() {
    return running && board.isGameRunning();
}
```

### Movimiento atómico — `synchronized`

El método `moveTo()` realiza dos operaciones que deben ser atómicas: verificar si la celda está libre y actualizar la posición. Sin sincronización, dos agentes podrían leer la celda como libre al mismo tiempo y moverse a ella simultáneamente.

**Solución:** bloque `synchronized` sobre el tablero como monitor:

```java
synchronized (board) {
    if (board.isOccupied(col, row, this)) return;
    setCol(col);
    setRow(row);
}
```

### `endGame` seguro — `AtomicBoolean`

Cuando varios agentes persiguen a Neo, es posible que dos hilos detecten la captura en el mismo ciclo y ambos llamen a `endGame()` simultáneamente, mostrando el diálogo dos veces.

**Solución:** `AtomicBoolean` con `compareAndSet`:

```java
private final AtomicBoolean gameRunning = new AtomicBoolean(true);

public void endGame(String message) {
    if (!gameRunning.compareAndSet(true, false)) return; // solo el primero pasa
    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(...));
}
```

`compareAndSet(true, false)` es atómico a nivel de CPU: solo el primer hilo que lo invoca cambia el valor y continúa; los demás reciben `false` y retornan inmediatamente.

### Visibilidad entre hilos — `volatile`

Los campos `col` y `row` de `Figure` son `volatile` para garantizar que cuando un hilo actualiza la posición de una figura, todos los demás hilos lean el valor actualizado sin caché de CPU:

```java
private volatile int col;
private volatile int row;
```

---

## Race Conditions

Durante el desarrollo se identificaron y corrigieron cuatro condiciones de carrera. A continuación se describe cada una: el problema original, por qué ocurría y cómo se resolvió.

---

### RC-1 — `endGame()` llamado múltiples veces

**Problema:** cuando varios agentes se acercan a Neo en el mismo ciclo de 300 ms, cada uno detecta la captura de forma independiente y llama a `endGame()` simultáneamente. El resultado era que el diálogo de fin de partida aparecía dos o más veces.

**Por qué ocurre:** con un simple `boolean`, la secuencia check → set no es atómica. Dos hilos pueden leer `gameRunning == true` al mismo tiempo y ambos continuar.

```
Hilo A (Agente 1): lee gameRunning = true  → entra a endGame
Hilo B (Agente 2): lee gameRunning = true  → entra a endGame  ← race condition
Hilo A: pone gameRunning = false, muestra diálogo
Hilo B: pone gameRunning = false, muestra diálogo (segunda vez)
```

**Solución:** `AtomicBoolean.compareAndSet(true, false)` — operación atómica a nivel de CPU. Solo el primer hilo que la ejecuta cambia el valor; todos los demás obtienen `false` y retornan sin hacer nada.

```java
private final AtomicBoolean gameRunning = new AtomicBoolean(true);

public void endGame(String message) {
    if (!gameRunning.compareAndSet(true, false)) return; // los demás hilos salen aquí
    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(...));
}
```

---

### RC-2 — Dos actores en la misma celda

**Problema:** dos agentes podían terminar en la misma celda simultáneamente.

**Por qué ocurre:** `moveTo()` realiza dos pasos separados: verificar si la celda está libre (`isOccupied`) y luego actualizar la posición (`setCol/setRow`). Entre esos dos pasos, otro hilo puede ejecutar exactamente lo mismo.

```
Hilo A: isOccupied(5,3) → false (celda libre)
Hilo B: isOccupied(5,3) → false (celda libre)  ← ambos ven libre la misma celda
Hilo A: setCol(5), setRow(3)
Hilo B: setCol(5), setRow(3)  ← ambos ocupan la misma celda
```

**Solución:** bloque `synchronized(board)` que hace atómica la verificación y la actualización. Solo un hilo a la vez puede ejecutar ese bloque.

```java
synchronized (board) {
    if (board.isOccupied(col, row, this)) return; // re-verifica con el lock tomado
    setCol(col);
    setRow(row);
}
```

---

### RC-3 — Posición stale de Neo al verificar captura

**Problema:** un agente capturaba la posición de Neo al inicio de su ciclo (`neoCol`, `neoRow`), luego se movía y comparaba su nueva posición con esos valores ya desactualizados. Neo podía haberse movido mientras tanto, generando capturas falsas o capturas perdidas.

```
Agente lee: neoCol=7, neoRow=4
Neo se mueve a col=8, row=4
Agente se mueve a col=7, row=4
Agente compara: getCol()==neoCol → 7==7 → ¡captura falsa!
```

**Solución:** leer la posición actual de Neo directamente de la lista de figuras **después** del movimiento del agente, no antes.

```java
moveTo(step[0], step[1]);

// Verificar con la posición actual de Neo, no la capturada antes del movimiento
for (Figure f : getBoard().getFigures()) {
    if (f instanceof Neo && f.getCol() == getCol() && f.getRow() == getRow()) {
        getBoard().endGame("Neo fue capturado.");
        return;
    }
}
```

---

### RC-4 — Visibilidad de posiciones entre hilos

**Problema:** cuando un hilo actualiza `col` o `row` de una figura, el valor puede quedar en el caché del núcleo de CPU y no ser visible inmediatamente para los demás hilos.

**Por qué ocurre:** la JVM puede optimizar lecturas de variables ordinarias usando cachés por hilo. Un hilo puede leer un valor desactualizado.

**Solución:** declarar `col` y `row` como `volatile`. Esto garantiza que toda escritura sea visible para todos los hilos de inmediato, sin cachés intermedios.

```java
private volatile int col;
private volatile int row;
```

---

## Estructura del Proyecto

```
src/main/java/edu/eci/arsw/threadmatrixgame/
├── Main.java                  Punto de entrada
├── model/
│   ├── Figure.java            Clase base abstracta
│   ├── Actor.java             Figura móvil (Runnable)
│   ├── Inmovil.java           Figura estática
│   ├── Neo.java               Protagonista con IA de evasión
│   ├── Agente.java            Antagonista con IA de persecución
│   ├── Telefono.java          Objetivo de Neo
│   ├── Muro.java              Obstáculo estático
│   └── PathFinder.java        BFS para cálculo de rutas
└── view/
    ├── GameBoard.java         Panel Swing del tablero
    └── GameFrame.java         Ventana principal con botones
```

---

## Ejecución

```
mvn compile exec:java
```

Al iniciar se piden por consola:
- Número de Agentes
- Número de Teléfonos
- Número de Muros

Luego se abre la ventana. Usar **Iniciar** para comenzar y **Detener** para pausar.

---

## Lógica de los Actores

### Neo

Neo aplica BFS (búsqueda en amplitud) con cuatro niveles de fallback:

| Nivel | Obstáculos considerados | Descripción |
|-------|------------------------|-------------|
| 1 | Muros + zona de peligro (radio 2 alrededor de agentes) | Ruta completamente segura |
| 2 | Muros + posiciones exactas de agentes | Ruta cautelosa |
| 3 | Solo muros | Ruta directa, acorralado |
| 4 | — | Fuga: elige la celda que maximiza distancia al agente más cercano |

### Agentes

Cada Agente calcula con BFS la ruta más corta hacia Neo. Sus obstáculos son:
- Muros
- Teléfonos (actúan como paredes para los agentes)
- Otros agentes (no se solapan entre sí)
