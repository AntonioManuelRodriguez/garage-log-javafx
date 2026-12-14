<div align="center">

# 🏁 GARAGE//LOG

**App de escritorio para llevar el control de tus coches: modificaciones, mantenimiento y gastos.**

Hecha con Java 17, JavaFX y SQLite. Tema oscuro neón, gráficas y avisos de mantenimiento automáticos.

[![Build](https://github.com/AntonioManuelRodriguez/garage-log-javafx/actions/workflows/build.yml/badge.svg)](https://github.com/AntonioManuelRodriguez/garage-log-javafx/actions/workflows/build.yml)
![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-2C5D8F?logo=java&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-local-003B57?logo=sqlite&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?logo=apachemaven&logoColor=white)
![JUnit](https://img.shields.io/badge/tests-JUnit%205-25A162?logo=junit5&logoColor=white)
![License](https://img.shields.io/badge/licencia-MIT-ff2e88)

<img src="docs/screenshots/01-dashboard.png" alt="Dashboard de Garage Log" width="900">

</div>

---

## ✨ Qué hace

Si te gustan los coches, sabes lo que pasa: entre piezas, revisiones e ITV acabas sin saber cuánto llevas metido ni cuándo te toca el próximo cambio de aceite. **Garage Log** lo apunta todo por ti.

| | |
|---|---|
| 🚗 **Mi garaje** | Ficha de cada coche con silueta en su color, matrícula, año, CV, km y motor. Cuánto llevas invertido de un vistazo. |
| ⚡ **Modificaciones** | Motor, escape, audio, llantas, suspensión… con estado **Instalada / Comprada / Wishlist**, precio, marca y taller. |
| 🔧 **Mantenimiento** | Aceite, ITV, frenos, distribución… La app **propone sola la próxima revisión** por fecha y km según el tipo. |
| ⚠️ **Avisos** | Te avisa de lo **vencido** y de lo que toca **pronto** (30 días o 1.000 km antes). |
| 📊 **Estadísticas** | Gasto por categoría, por mes y por coche, media mensual, mes más caro y coste de mantenimiento por cada 1.000 km. |
| 📄 **Exportar a CSV** | Historial completo de un coche listo para abrir en Excel (por si algún día lo vendes). |
| 🔍 **Filtros** | Por coche, categoría, estado y búsqueda por texto, con totales que se recalculan al momento. |

## 📸 Capturas

<table>
  <tr>
    <td><img src="docs/screenshots/02-garage.png" alt="Mi garaje"><p align="center"><b>Mi garaje</b></p></td>
    <td><img src="docs/screenshots/05-stats.png" alt="Estadísticas"><p align="center"><b>Estadísticas</b></p></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/03-mods.png" alt="Modificaciones"><p align="center"><b>Modificaciones</b></p></td>
    <td><img src="docs/screenshots/04-maintenance.png" alt="Mantenimiento"><p align="center"><b>Mantenimiento y avisos</b></p></td>
  </tr>
</table>

<p align="center">
  <img src="docs/screenshots/06-mods-supra.png" alt="Filtro por coche" width="700"><br>
  <b>Filtrando las mods del Supra desde «Ver mods»</b>
</p>

> Las capturas se generan con la propia app (`ScreenshotTool`), así que son 100 % reales.

## 🚀 Cómo arrancarlo

Necesitas **Java 17 o superior** y **Maven**. No hace falta instalar ninguna base de datos.

```bash
git clone https://github.com/AntonioManuelRodriguez/garage-log-javafx.git
cd garage-log-javafx
mvn javafx:run
```

La primera vez se carga un garaje de ejemplo (un Mercedes Clase B, un Toyota Supra A80 y un BMW M3 E92) para que veas cómo funciona. Tus datos se guardan en `~/.garagelog/garage.db`; si quieres empezar de cero, borra ese archivo.

### Crear el `.jar` ejecutable

```bash
mvn package
java -jar target/garage-log-1.0.0-all.jar
```

### Pasar los tests

```bash
mvn test
```

### Abrirlo en IntelliJ

`File → Open` → elige la carpeta del proyecto → IntelliJ detecta el `pom.xml` solo. Para ejecutar: panel **Maven → Plugins → javafx → javafx:run**.

## 🏗️ Arquitectura

Arquitectura en capas: la interfaz **nunca** habla directamente con la base de datos.

```mermaid
flowchart LR
    UI["🖥️ UI (JavaFX)<br/>views · dialogs · components"] --> S["⚙️ Servicios<br/>GarageService · ExportService"]
    S --> D["🗄️ DAO<br/>CarDao · ModificationDao · MaintenanceDao"]
    D --> DB[("SQLite<br/>garage.db")]
    M["📦 Modelo<br/>records + enums"] -.-> UI
    M -.-> S
    M -.-> D
```

```
src/main/java/es/amrp/garagelog/
├── App.java / Launcher.java      # Arranque (Launcher es para el .jar)
├── model/                        # Car, Modification, Maintenance (records) + enums
├── db/                           # Conexión SQLite y creación de tablas
├── dao/                          # CRUD con PreparedStatement
├── service/                      # Lógica: gastos, estadísticas, avisos, CSV, datos de demo
├── util/                         # Formato español de dinero, km y fechas
└── ui/
    ├── MainWindow.java           # Menú lateral + navegación
    ├── view/                     # Dashboard, Garaje, Mods, Mantenimiento, Estadísticas
    ├── dialog/                   # Formularios con validación
    └── component/                # StatCard, Badge, Toast, CarSilhouette, Icons
src/main/resources/.../css/garage.css   # Tema oscuro neón
src/test/java/                          # Tests JUnit 5 + generador de capturas
```

### Decisiones técnicas

- **Records de Java** para el modelo: inmutables, sin getters/setters de relleno.
- **SQLite con `ON DELETE CASCADE`**: al borrar un coche se borran sus mods y revisiones.
- **Inyección de la fecha** en `GarageService` (`Supplier<LocalDate>`) para que los tests de avisos no dependan del día en que se ejecutan.
- **Interfaz 100 % vectorial**: iconos SVG y siluetas de coche dibujadas con `SVGPath`, sin imágenes externas.
- **Integración continua** con GitHub Actions: cada push compila, pasa los tests y genera el `.jar`.

## 🧪 Tests

13 tests con JUnit 5 sobre una base de datos SQLite en memoria:

- CRUD y borrado en cascada
- Validaciones (marca obligatoria, años imposibles, precios negativos)
- La wishlist no cuenta como gasto
- Gasto por mes y por categoría
- Niveles de aviso (vencido, pronto, al día) y que solo cuente la última revisión de cada tipo
- El cuentakilómetros nunca va hacia atrás
- Exportación CSV (cabecera, comillas, total)

## 🗺️ Próximas mejoras

- [ ] Fotos reales de cada coche
- [ ] Exportar a PDF
- [ ] Recordatorios con notificación del sistema
- [ ] Modo claro
- [ ] Consumo de combustible por repostaje

## 👤 Autor

**Antonio Manuel Rodríguez Palenzuela** · Estudiante de DAM

[![GitHub](https://img.shields.io/badge/GitHub-AntonioManuelRodriguez-181717?logo=github)](https://github.com/AntonioManuelRodriguez)

---

<div align="center"><sub>Hecho con ☕ y gasolina · Licencia MIT</sub></div>
