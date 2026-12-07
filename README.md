# Kata 6 – Persistencia con SQLite y MySQL

## Objetivo
Crea un programa en Java que lee y guarda personas en una base de datos SQLite, separando la lógica (`architecture`) de las bases de datos y librerías externas (`infrastructure`) mediante puertos y adaptadores. El mismo caso de uso funciona con SQLite, con MySQL (en Docker) y con una API de internet, sin cambiar su código.

## Cómo compilar y ejecutar
Abrir el proyecto en IntelliJ IDEA como proyecto Maven. Abrir Docker Desktop y, en IntelliJ, arrancar `docker-compose.yaml` con la doble flecha verde junto a `services:`. Se levantan MySQL (puerto 3306) y Adminer (`http://localhost:8080`). Después, ejecutar la clase `Main` con la VM option `--enable-native-access=ALL-UNNAMED`, que evita el aviso del driver de SQLite. La base de datos SQLite (`people.db`) y las tablas se crean solas al ejecutar.

## Dependencias y versiones de JDK
* JDK 26
* sqlite-jdbc 3.54.1.0
* mysql-connector-j 26.10.0
* Gson 2.15.0
* Docker Desktop (para MySQL 8.4 y Adminer)

## Estructura y clases principales
* `architecture.Person`: modelo inmutable (record) con `id`, `name` y `birthday`. No sabe nada de bases de datos.
* `architecture.PersonStore`: puerto de salida con `load(id)`, `loadAll()` y `add(...)`. Extiende `Closeable` para usarse con try-with-resources.
* `architecture.PersonStoreException`: excepción propia del dominio. Cada adaptador traduce a ella sus errores técnicos.
* `architecture.ImportPeople`: caso de uso que copia las personas de un `PersonStore` a otro. Solo conoce la interfaz.
* `infrastructure.SqlitePersonStore`: adaptador SQLite. Crea la tabla `people`, usa consultas parametrizadas con `PreparedStatement` y convierte cada fila en un `Person` en `personFrom`.
* `infrastructure.MySqlPersonStore`: adaptador MySQL, igual que el de SQLite salvo la conexión y los tipos SQL.
* `infrastructure.RandomPersonStore`: adaptador de solo lectura que trae personas de la API randomuser.me.
* `Main`: único sitio donde se eligen los adaptadores. Importa personas de la API a SQLite, consulta por id y copia SQLite a MySQL.

Tabla `people` en SQLite:

```sql
CREATE TABLE IF NOT EXISTS people (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    birthday INTEGER NOT NULL
);
```

## Ejemplo de entrada y salida
Entrada: 10 personas de `https://randomuser.me/api/?nat=es&results=10`

Salida:

```
=== API -> SQLite ===
Person[id=1, name=..., birthday=...]
... (10 personas)
load(2) -> Person[id=2, name=..., birthday=...]
load(99) -> not found
=== SQLite -> MySQL ===
Person[id=1, name=..., birthday=...]
... (las mismas 10 personas)
```

## Repeticiones
La kata se ha repetido tres veces, escribiendo el código desde cero en cada una:

* `develop`: versión base, importando 3 personas.
* `develop-2`: variación: 5 personas y consulta parametrizada por id (`load(2)` y `load(99)`).
* `develop-3`: variación: 10 personas españolas (`nat=es`). Es la versión grabada en el vídeo.

La versión final está en `master`.

## Verificación
* Entrada correcta: las 10 personas de la API se guardan en SQLite y aparecen las mismas en MySQL y en la tabla `people` de Adminer.
* Consulta por id: `load(2)` devuelve esa persona y `load(99)` devuelve `not found`, sin error.
* Fallo de conexión: con el contenedor de MySQL parado, la parte de SQLite sigue funcionando y se muestra `ERROR: Cannot connect to MySQL at //localhost:3306/people`.
* Ruta incorrecta de SQLite: si la carpeta no existe, se muestra `ERROR: Cannot open SQLite database at ...`. Si solo se borra `people.db`, SQLite lo vuelve a crear vacío.
* Cambiar SQLite por otro almacenamiento no obliga a cambiar el caso de uso, porque recibe el puerto `PersonStore` y no la clase concreta: basta con crear otro adaptador y cambiar una línea en `Main`.

## Video
https://youtu.be/06k3A1oOIdo