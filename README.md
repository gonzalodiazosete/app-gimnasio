# App Gimnasio

Aplicación de consola en Java para guardar rutinas de gimnasio y estimar las calorías quemadas en el día.

## Funciones

- Crear un perfil con altura y peso
- Crear una rutina por día con sus ejercicios (series, repeticiones, peso y descanso)
- Ver la rutina de un día o todas las rutinas
- Eliminar rutinas
- Estimar las calorías quemadas sumando entrenamiento y pasos

## Tecnologías

- Java 21
- SQLite con JDBC
- Maven
- Patrón DAO

## Cómo ejecutarla

1. Clona el repositorio: `git clone https://github.com/gonzalodiazosete/app-gimnasio.git`
2. En Eclipse: **File → Import → Maven → Existing Maven Projects**
3. Ejecuta `gymApp.Main` como **Java Application**

No hace falta instalar ninguna base de datos: el fichero `gym.db` se crea solo al ejecutar la aplicación.

## Mejoras futuras

- Versión móvil para Android
- Historial de entrenamientos por fecha
