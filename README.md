# Creature Nexus

Juego de cartas web desarrollado con **Java 21, Spring Boot 4, Thymeleaf, Spring Data JPA y MySQL**.
Proyecto de Desarrollo Web en Entorno Servidor (2.º DAW).

---

## 1. Requisitos

- Java 21
- MySQL 8 (por ejemplo, MySQL Server + MySQL Workbench)
- Visual Studio Code con *Extension Pack for Java* y *Spring Boot Extension Pack* (o cualquier IDE con Maven)

## 2. Configurar MySQL

Ejecutar en MySQL Workbench (conectado como `root`):

```sql
CREATE DATABASE IF NOT EXISTS creature_nexus;
CREATE USER IF NOT EXISTS 'nexus'@'localhost' IDENTIFIED BY 'nexus';
GRANT ALL PRIVILEGES ON creature_nexus.* TO 'nexus'@'localhost';
FLUSH PRIVILEGES;
```

La conexión está en `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/creature_nexus?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false
spring.datasource.username=nexus
spring.datasource.password=nexus
spring.jpa.hibernate.ddl-auto=update
```

## 3. Preparar los datos iniciales (solo la primera vez)

Los datos de los CSV del profesor (3 tipos, 18 cartas, 3 mazos del ordenador y 24 asociaciones)
están en `src/main/resources/import.sql`. Las claves foráneas se resuelven con subconsultas usando
los **códigos de los CSV** (`F01`, `A02`, `FURIA`...).

Hibernate solo ejecuta `import.sql` cuando **crea** las tablas, por eso se usa el perfil `datos`
(`application-datos.properties`, con `ddl-auto=create`):

1. En `application.properties`, activar la línea: `spring.profiles.active=datos`
2. Arrancar la aplicación una vez (se crean las tablas y se cargan los datos).
3. Parar la aplicación y volver a comentar la línea: `#spring.profiles.active=datos`
4. Arrancar de nuevo con normalidad (`ddl-auto=update`): los datos se conservan y no se duplican.

> ⚠️ El perfil `datos` borra y vuelve a crear las tablas: no dejarlo activado.

Comprobación en MySQL:

```sql
SELECT (SELECT COUNT(*) FROM tipos) AS tipos, (SELECT COUNT(*) FROM cartas) AS cartas,
       (SELECT COUNT(*) FROM mazos) AS mazos, (SELECT COUNT(*) FROM mazo_carta) AS asociaciones;
-- Resultado esperado: 3 · 18 · 3 · 24
```

## 4. Arrancar la aplicación

Ejecutar `CreaturenexusApplication.java` (botón *Run* en VS Code) y abrir **http://localhost:8080**.

## 5. Estructura del proyecto

```
controllers/   InicioController, CartaController, MazoController, PartidaController, HistorialController
services/      CartaService, MazoService, PartidaService (reglas de mazos y de combate)
repositories/  TipoRepository, CartaRepository, MazoRepository, PartidaRepository (Spring Data JPA)
models/        Entidades: Tipo, Carta, Mazo, Partida
               Formularios: CartaForm, MazoForm, PartidaForm
               Partida en juego: PartidaEnCurso, ResultadoRonda (no se guardan en MySQL)
config/        WebConfig (sirve las imágenes subidas en /uploads/**)
templates/     Vistas Thymeleaf + fragments/comunes.html (cabecera y pie) y fragments/tarjetas.html (carta y mazo)
```

## 6. Modelo de datos

| Tabla | Contenido | Relación |
|---|---|---|
| `tipos` | Fuego, Agua, Planta | |
| `cartas` | Criaturas (nombre único, ataque, defensa, imagen) | N:1 con `tipos` (`tipo_id`) |
| `mazos` | Mazos del jugador y del ordenador (`predefinido = true`) | N:M con `cartas` |
| `mazo_carta` | Composición de cada mazo | Tabla intermedia (`mazo_id`, `carta_id`) |
| `partidas` | Historial de partidas **terminadas** | Guarda los nombres de los mazos como texto |

- El **coste** de una carta no se guarda: se calcula (`ataque + defensa`).
- Los **nombres de los mazos** se copian como texto en `partidas`, para conservar el nombre histórico
  aunque el mazo se renombre o se elimine.

## 7. Reglas de combate

1. **Ventaja de elemento**: Fuego gana a Planta, Planta gana a Agua y Agua gana a Fuego.
   La criatura con ventaja suma **+3 a su ataque**.
2. **Margen** de cada criatura = ataque (con el +3 si lo tiene) − defensa de la criatura rival.
3. Gana la ronda el **mayor margen**. Si son iguales, la ronda es **empate**.
4. Gana la partida quien gane más rondas; las rondas empatadas no suman a nadie.

Las reglas se aplican en Java en `PartidaService.resolverCombate(...)` y se explican en la página
`/reglas`, enlazada desde el inicio.

## 8. Decisiones de diseño

- **Partida en curso**: se guarda en la sesión HTTP (`PartidaEnCurso`), con listas Java para la mano,
  las cartas por repartir, los descartes y las cartas del ordenador. Solo al terminar se guarda
  una fila en `partidas`. Si se abandona, se elimina de la sesión y no se guarda.
- **Control de jugadas** (en el servidor): no se puede jugar una carta que no esté en la mano,
  repetir una ronda (se envía el número de ronda y se compara con la actual) ni jugar en una
  partida terminada.
- **Imágenes subidas**: JPG o PNG de 1 MB como máximo. Se guardan en la carpeta `uploads/`
  del proyecto (fuera de `src`, persisten tras reiniciar) y en MySQL se guarda su ruta.
  Sin imagen, se usa la ilustración predeterminada del elemento.
- **Protecciones**: las cartas que están en algún mazo y los mazos del ordenador no se pueden
  editar ni eliminar; se comprueba en el servidor tanto en el GET como en el POST.
