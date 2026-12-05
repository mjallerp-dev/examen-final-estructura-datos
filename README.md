# Sistema Hospitalario: Organigrama y Red de Traslados

Examen final de **Estructuras de Datos – Unidad IV: Árboles y Grafos aplicados a la solución de problemas**.
**Caso 10: Hospital.**

Aplicación de consola en Java que modela un hospital desde dos perspectivas dentro de un mismo sistema:

- **Organigrama (árbol general):** cómo está organizada la institución en áreas, servicios, especialidades y subespecialidades.
- **Red de traslados (grafo dirigido y ponderado):** cómo se remiten los pacientes entre servicios y cuánto tarda cada traslado.

Ambas estructuras comparten los mismos objetos: una unidad como *Cardiología* es un nodo del organigrama y, al mismo tiempo, un vértice de la red de traslados.

---

## Tabla de contenido

1. [Análisis del problema](#análisis-del-problema)
2. [Diseño del árbol](#diseño-del-árbol)
3. [Diseño del grafo](#diseño-del-grafo)
4. [Integración árbol–grafo](#integración-árbolgrafo)
5. [Estructura del proyecto](#estructura-del-proyecto)
6. [Requisitos y ejecución](#requisitos-y-ejecución)
7. [Menú de la aplicación](#menú-de-la-aplicación)
8. [Datos iniciales](#datos-iniciales)
9. [Pruebas sugeridas](#pruebas-sugeridas)
10. [Autor](#autor)

---

## Análisis del problema

| Parte del problema | Estructura | Por qué |
|---|---|---|
| Organización del hospital: cada unidad depende administrativamente de **una sola** unidad superior | **Árbol general** | Relación jerárquica padre → hijo, con una única raíz (el Hospital) y sin ciclos |
| Remisión de pacientes entre servicios | **Grafo dirigido y ponderado** | Una unidad remite a varias y recibe de varias, las relaciones cruzan la jerarquía y pueden formar ciclos |

Un traslado como *Urgencias Adultos → Cardiología* conecta unidades de áreas distintas, por lo que no puede representarse con la jerarquía del organigrama.

---

## Diseño del árbol

- **Tipo:** árbol general (`ArbolGeneral<T>`). Un servicio puede tener cualquier número de especialidades, así que un árbol binario no representaría la realidad.
- **Nodo:** `NodoArbol<T>` guarda el dato, la referencia al padre y una `List` de hijos.
- **Raíz:** el Hospital (nivel 0).
- **Relación padre → hijo:** "pertenece a / depende administrativamente de".
- **Jerarquía permitida:**

  | Nivel | Tipo de unidad | Padre permitido |
  |---|---|---|
  | 0 | Hospital | — (raíz) |
  | 1 | Área | Hospital |
  | 2 | Servicio | Área |
  | 3 | Especialidad | Servicio |
  | 4 | Subespecialidad | Especialidad |

- **Operaciones:** insertar bajo un padre, buscar por código, modificar, eliminar, reubicar, consultar hijos, padre, nivel y altura (del árbol o de un subárbol).
- **Recorridos:**
  - **Preorden (profundidad):** visita la unidad y luego todas sus dependencias antes de pasar a la siguiente rama. Recursivo.
  - **Por niveles (anchura):** usa una cola y muestra todas las unidades de un nivel antes de bajar al siguiente.
- **Política de eliminación:** no se permite eliminar el Hospital ni una unidad que tenga dependencias. Primero deben reubicarse o eliminarse sus unidades hijas, como ocurriría al cerrar un servicio real.
- **Nivel:** número de pasos desde la unidad hasta la raíz, subiendo por los padres.
- **Altura:** 0 para una hoja; para cualquier otro nodo, 1 + la mayor altura de sus hijos.

---

## Diseño del grafo

- **Vértices:** unidades asistenciales (Servicios, Especialidades y Subespecialidades). El Hospital y las Áreas son administrativos y no reciben pacientes.
- **Aristas:** "un paciente puede ser remitido de A a B".
- **Dirigido:** que Urgencias remita a UCI no implica que UCI remita a Urgencias.
- **Ponderado:** el peso es el tiempo de traslado en minutos.
- **Almacenamiento:** lista de adyacencia `Map<T, List<Arista<T>>>` implementada sin librerías externas.
- **Operaciones:** agregar y eliminar vértices y conexiones, modificar el tiempo de traslado, consultar vecinos, verificar conexión directa, grado de salida (remisiones enviadas) y grado de entrada (remisiones recibidas).
- **Recorridos:**
  - **BFS:** cola + conjunto de visitados. Agrupa las unidades por número de traslados desde el inicio.
  - **DFS:** recursivo + conjunto de visitados. Sigue una cadena de remisiones hasta el final antes de retroceder.
- **Problema concreto resuelto:**
  - **Ruta de traslado más rápida** con **Dijkstra** (`PriorityQueue`).
  - **Ruta con menos traslados** con BFS y registro de predecesores.
  - Ambas permiten ver que la ruta con menos traslados no siempre es la más rápida.

---

## Integración árbol–grafo

`HospitalService` administra las dos estructuras y mantiene su consistencia:

| Acción en el organigrama | Efecto en la red de traslados |
|---|---|
| Registrar un Servicio, Especialidad o Subespecialidad | Se agrega automáticamente como vértice |
| Registrar un Área | No participa en la red |
| Eliminar una unidad | Se elimina del grafo junto con todos sus traslados de entrada y salida |
| Modificar nombre, responsable o camas | El cambio se ve en ambas estructuras (es el mismo objeto) |
| Reubicar una unidad | Conserva sus traslados (cambia de padre, no de identidad) |

Los traslados solo pueden registrarse entre unidades que existen en el organigrama y que pueden recibir pacientes.

---

## Estructura del proyecto

```
src/main/java/com/mjallerp/
├── Main.java                     Punto de entrada: carga los datos y abre el menú
├── model/
│   ├── TipoUnidad.java           Tipos de unidad, código numérico y reglas de jerarquía
│   └── UnidadHospitalaria.java   Entidad del problema (código, nombre, tipo, responsable, camas)
├── tree/
│   ├── NodoArbol.java            Nodo genérico con padre e hijos
│   └── ArbolGeneral.java         Árbol general genérico: inserción, búsqueda, recorridos, nivel, altura
├── graph/
│   ├── Arista.java               Conexión ponderada hacia un destino
│   ├── GrafoDirigido.java        Lista de adyacencia, BFS, DFS, caminos y Dijkstra
│   └── Ruta.java                 Resultado de una búsqueda de ruta
├── service/
│   └── HospitalService.java      Reglas del hospital e integración árbol–grafo
├── data/
│   └── DatosIniciales.java       Datos de prueba del hospital
└── ui/
    └── MenuConsola.java          Interacción con el usuario
```

Las estructuras (`tree` y `graph`) son genéricas y no conocen el dominio. Las reglas del hospital están en `service`, y la interacción con el usuario en `ui`.

---

## Requisitos y ejecución

- **Java 17** o superior
- **Maven** (opcional; también se puede ejecutar directamente desde el IDE)

### Desde IntelliJ IDEA

1. Abrir la carpeta del proyecto.
2. Ejecutar `src/main/java/com/mjallerp/Main.java`.

### Desde la terminal con Maven

```bash
mvn compile
java -cp target/classes com.mjallerp.Main
```

### Desde la terminal sin Maven

```bash
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java -cp out com.mjallerp.Main
```

---

## Menú de la aplicación

```
 ORGANIGRAMA DEL HOSPITAL
  1. Registrar unidad hospitalaria
  2. Ver organigrama del hospital
  3. Buscar unidad
  4. Consultar dependencias y unidad superior
  5. Recorrer organigrama
  6. Consultar nivel y altura
  7. Modificar datos de una unidad
  8. Reubicar unidad en el organigrama
  9. Eliminar unidad
 RED DE TRASLADOS DE PACIENTES
 10. Registrar ruta de traslado
 11. Eliminar ruta de traslado
 12. Modificar tiempo de traslado
 13. Ver remisiones de una unidad
 14. Verificar traslado directo entre unidades
 15. Explorar red de remisiones por niveles (BFS)
 16. Explorar red de remisiones en profundidad (DFS)
 17. Buscar ruta con menos traslados
 18. Buscar ruta de traslado más rápida (Dijkstra)
 19. Ver red completa de traslados
 SISTEMA
 20. Resumen completo del sistema
  0. Salir
```

Al registrar una unidad, el tipo se elige por número:

```
  1. Hospital
  2. Área
  3. Servicio
  4. Especialidad
  5. Subespecialidad
```

---

## Datos iniciales

### Organigrama (23 unidades, altura 4)

```mermaid
flowchart TD
    HU["Hospital Universitario<br/>HU"]
    HU --> AUR["Área de Urgencias<br/>AUR"]
    HU --> ACL["Área Clínica<br/>ACL"]
    HU --> AQX["Área Quirúrgica<br/>AQX"]
    HU --> ACC["Área de Cuidado Crítico<br/>ACC"]
    HU --> ADX["Área de Apoyo Diagnóstico<br/>ADX"]
    AUR --> URA["Urgencias Adultos<br/>URA"]
    AUR --> URP["Urgencias Pediátricas<br/>URP"]
    ACL --> MIN["Medicina Interna<br/>MIN"]
    ACL --> PED["Pediatría<br/>PED"]
    AQX --> CGE["Cirugía General<br/>CGE"]
    AQX --> ORT["Ortopedia<br/>ORT"]
    ACC --> UCIA["UCI Adultos<br/>UCIA"]
    ACC --> UCIN["UCI Neonatal<br/>UCIN"]
    ADX --> IMG["Imagenología<br/>IMG"]
    ADX --> LAB["Laboratorio Clínico<br/>LAB"]
    MIN --> CARD["Cardiología<br/>CARD"]
    MIN --> NEUM["Neumología<br/>NEUM"]
    PED --> NEO["Neonatología<br/>NEO"]
    CGE --> CVA["Cirugía Vascular<br/>CVA"]
    ORT --> COL["Cirugía de Columna<br/>COL"]
    CARD --> HEMO["Hemodinamia<br/>HEMO"]
    CARD --> ELEC["Electrofisiología<br/>ELEC"]
```

```
Hospital Universitario [HU]
├── Área de Urgencias [AUR]
│   ├── Urgencias Adultos [URA]
│   └── Urgencias Pediátricas [URP]
├── Área Clínica [ACL]
│   ├── Medicina Interna [MIN]
│   │   ├── Cardiología [CARD]
│   │   │   ├── Hemodinamia [HEMO]
│   │   │   └── Electrofisiología [ELEC]
│   │   └── Neumología [NEUM]
│   └── Pediatría [PED]
│       └── Neonatología [NEO]
├── Área Quirúrgica [AQX]
│   ├── Cirugía General [CGE]
│   │   └── Cirugía Vascular [CVA]
│   └── Ortopedia [ORT]
│       └── Cirugía de Columna [COL]
├── Área de Cuidado Crítico [ACC]
│   ├── UCI Adultos [UCIA]
│   └── UCI Neonatal [UCIN]
└── Área de Apoyo Diagnóstico [ADX]
    ├── Imagenología [IMG]
    └── Laboratorio Clínico [LAB]
```

### Red de traslados (17 unidades, 27 rutas; peso en minutos)

```mermaid
flowchart LR
    URA -- 25 --> UCIA
    URA -- 5 --> CARD
    URA -- 4 --> IMG
    URA -- 8 --> CGE
    URA -- 7 --> ORT
    CARD -- 3 --> HEMO
    CARD -- 6 --> ELEC
    CARD -- 15 --> UCIA
    HEMO -- 4 --> UCIA
    ELEC -- 6 --> CARD
    IMG -- 6 --> NEUM
    IMG -- 9 --> CVA
    IMG -- 2 --> LAB
    NEUM -- 10 --> UCIA
    CGE -- 5 --> CVA
    CVA -- 7 --> UCIA
    ORT -- 6 --> COL
    COL -- 12 --> UCIA
    UCIA -- 10 --> MIN
    MIN -- 4 --> CARD
    MIN -- 5 --> NEUM
    MIN -- 3 --> LAB
    URP -- 5 --> PED
    URP -- 20 --> UCIN
    PED -- 6 --> NEO
    NEO -- 3 --> UCIN
    UCIN -- 8 --> PED
```

| Origen | Remite a (minutos) |
|---|---|
| Urgencias Adultos (URA) | UCIA (25), CARD (5), IMG (4), CGE (8), ORT (7) |
| Urgencias Pediátricas (URP) | PED (5), UCIN (20) |
| Medicina Interna (MIN) | CARD (4), NEUM (5), LAB (3) |
| Pediatría (PED) | NEO (6) |
| Cirugía General (CGE) | CVA (5) |
| Ortopedia (ORT) | COL (6) |
| UCI Adultos (UCIA) | MIN (10) |
| UCI Neonatal (UCIN) | PED (8) |
| Imagenología (IMG) | NEUM (6), CVA (9), LAB (2) |
| Laboratorio Clínico (LAB) | — |
| Cardiología (CARD) | HEMO (3), ELEC (6), UCIA (15) |
| Neumología (NEUM) | UCIA (10) |
| Neonatología (NEO) | UCIN (3) |
| Cirugía Vascular (CVA) | UCIA (7) |
| Cirugía de Columna (COL) | UCIA (12) |
| Hemodinamia (HEMO) | UCIA (4) |
| Electrofisiología (ELEC) | CARD (6) |

**Casos que permiten demostrar los datos:**

- **Vértices con varias conexiones:** URA envía 5 remisiones y UCIA recibe 6.
- **Rutas alternativas:** URA → UCIA directo (25 min) o URA → CARD → HEMO → UCIA (12 min).
- **Camino de más de dos conexiones:** URA → CARD → HEMO → UCIA.
- **Conexiones inexistentes:** URA → HEMO no es directa; UCIA → URA no existe (grafo dirigido).
- **Ciclos:** CARD ⇄ ELEC; UCIA → MIN → CARD → HEMO → UCIA; PED → NEO → UCIN → PED.
- **Componentes separados:** la red pediátrica (URP, PED, NEO, UCIN) no es alcanzable desde URA.
- **BFS y DFS diferentes** desde el mismo inicio.

---

## Pruebas sugeridas

| Operación (opción del menú) | Datos | Resultado esperado |
|---|---|---|
| Buscar unidad (3) | `CARD` / `XYZ` | Encuentra Cardiología / indica que no existe |
| Consultar dependencias (4) | `MIN` | Superior: Área Clínica. Dependientes: Cardiología, Neumología |
| Consultar nivel y altura (6) | `HEMO` | Nivel 4, altura de su subárbol 0, altura del organigrama 4 |
| Eliminar unidad (9) | `MIN` | Rechazado: tiene 2 unidades dependientes |
| Eliminar unidad (9) | `HEMO` | Se elimina del organigrama y de la red junto con 2 traslados |
| Registrar ruta de traslado (10) | `URA` → `ACL` | Rechazado: un Área no participa en la red |
| Verificar traslado directo (14) | `URA` → `HEMO` | No existe traslado directo |
| BFS (15) | `URA` | Nivel 1: UCIA, CARD, IMG, CGE, ORT. Nivel 2: MIN, HEMO, ELEC, NEUM, CVA, LAB, COL |
| DFS (16) | `URA` | URA, UCIA, MIN, CARD, HEMO, ELEC, NEUM, LAB, IMG, CVA, CGE, ORT, COL |
| Ruta con menos traslados (17) | `URA` → `NEO` | No existe ruta |
| Ruta más rápida (18) | `URA` → `UCIA` | URA → CARD → HEMO → UCIA, 3 traslados, 12 min (el directo toma 25) |
| Modificar tiempo (12) y luego ruta más rápida (18) | `URA` → `UCIA` = 9 min | La ruta más rápida pasa a ser el traslado directo (9 min) |

---

## Autor

- **Estudiante:** Miguel Angel Jaller Piñeres
- **Asignatura:** Estructuras de Datos
- **Video de sustentación:** _pendiente_
