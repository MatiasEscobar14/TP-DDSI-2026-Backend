# Guía: generar el DER de tu servicio con Liam ERD

Esta guía explica cómo generar el diagrama entidad-relación (DER) de tu microservicio a partir de tu base MySQL local, usando **tbls** + **Liam ERD**. Cada uno genera el DER de su propio servicio contra su propia base local — no hace falta coordinar con el resto del equipo ni tocar el código del proyecto.

## Por qué este camino

Nuestro esquema lo genera Hibernate en runtime (`spring.jpa.hibernate.ddl-auto=update`), no hay migraciones versionadas (Flyway/Liquibase) ni un DDL committeado. Liam ERD no lee entidades JPA directamente ni se conecta a una base en vivo por sí solo — necesita un archivo de esquema. Como usamos MySQL, la documentación oficial de Liam recomienda usar **tbls** para introspeccionar la base y exportarla a JSON, que es lo que Liam sabe leer.

## 1. Instalar las herramientas (una sola vez por máquina)

### Node.js
Si no lo tenés, bajalo de [nodejs.org](https://nodejs.org/) (versión LTS, instalador `.msi` en Windows). Después de instalar, **cerrá y volvé a abrir la terminal** y verificá:

```powershell
node --version
npm --version
```

Si `npm` tira un error de "ejecución de scripts deshabilitada" en PowerShell, corré una vez:

```powershell
Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
```

(Esto solo habilita scripts locales para tu usuario, es la configuración estándar de cualquier entorno de desarrollo con Node.)

### tbls

**Windows:** no tiene paquete en Scoop/Chocolatey/winget, hay que bajar el binario a mano:
1. Andá a [github.com/k1LoW/tbls/releases/latest](https://github.com/k1LoW/tbls/releases/latest) y descargá el `.zip` que diga `windows_amd64`.
2. Creá una carpeta, por ejemplo `C:\tools\tbls\`, y descomprimí el `.zip` ahí (debe quedar `C:\tools\tbls\tbls.exe`).
3. Agregala al PATH de tu usuario:
   ```powershell
   [Environment]::SetEnvironmentVariable("Path", $env:Path + ";C:\tools\tbls", "User")
   ```
4. Cerrá y volvé a abrir PowerShell, y verificá:
   ```powershell
   tbls version
   ```

**macOS:** `brew install tbls`

**Linux:** bajar el binario correspondiente de la misma [página de releases](https://github.com/k1LoW/tbls/releases/latest).

### Liam CLI
No requiere instalación: se usa con `npx`, que lo descarga la primera vez que lo corrés.

## 2. Preparar tu base local

1. Asegurate de tener MySQL corriendo localmente.
2. Si la base de tu servicio todavía no existe, creala (a menos que tu `application.properties` tenga `createDatabaseIfNotExist=true` en la URL, en cuyo caso se crea sola al levantar el servicio).
3. Levantá tu servicio (desde IntelliJ, ejecutando la clase `*Application` — **no** corriendo `mvn test`, que puede fallar por otras cosas) para que Hibernate cree las tablas.
4. Confirmá que las tablas se crearon (podés chequearlo con la pestaña **Database** de IntelliJ).

> Si tu `application.properties` tiene una contraseña de MySQL distinta a la que usás en tu máquina, vas a tener que ajustarla localmente (o pasarla por variable de entorno en la Run Configuration de IntelliJ) — no es un problema del código, es que cada uno tiene su propio MySQL local con su propia contraseña de `root`.

## 3. Generar el `schema.json` con tbls

Primero creá una carpeta de trabajo **fuera del repo del proyecto**, para no dejar archivos generados mezclados con el código. Por ejemplo:

```powershell
mkdir C:\Users\<tu_usuario>\der-<tu_servicio>
cd C:\Users\<tu_usuario>\der-<tu_servicio>
```

(Podés usar cualquier carpeta que prefieras — el único requisito es que no esté dentro del repo, salvo que el equipo decida más adelante versionar los DER, en cuyo caso se avisará dónde correrlo dentro del proyecto.)

Parado ahí, corré:

```powershell
tbls out -t json -o schema.json "mysql://root:<tu_password>@127.0.0.1:3306/<nombre_de_tu_base>"
```

Reemplazá `<tu_password>` por tu contraseña real de MySQL, y `<nombre_de_tu_base>` por el nombre de la base de tu servicio (por ejemplo `donaciones`, `notificaciones_db`, etc., según lo que tenga tu `application.properties`).

**Importante:** usá `127.0.0.1` en vez de `localhost`. En algunas máquinas Windows, `tbls` intenta resolver `localhost` por DNS externo y tira un timeout (`dial tcp: lookup localhost ... i/o timeout`). Con la IP directa se evita ese problema.

Esto debería tardar solo unos segundos — tbls únicamente lee la estructura de la base (tablas, columnas, FKs), no datos.

## 4. Generar el DER con Liam

```powershell
npx @liam-hq/cli erd build --format tbls --input schema.json --output-dir der-<tu_servicio>
```

Por ejemplo: `--output-dir der-notificaciones`.

## 5. Ver el resultado

Abrí `der-<tu_servicio>\index.html` en el navegador (doble clic). Si no carga bien por rutas relativas, serví la carpeta con:

```powershell
npx serve der-<tu_servicio>
```

Deberías ver un diagrama interactivo (con zoom, pan y filtrado) con las tablas de tu servicio y sus relaciones.

## Problemas comunes

| Problema | Causa | Solución |
|---|---|---|
| `npm` no reconocido | Node no instalado o falta reabrir la terminal | Instalar Node, reabrir PowerShell |
| Error de "ejecución de scripts deshabilitada" | Política de PowerShell por defecto | `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned` |
| `tbls` no reconocido | No se agregó al PATH, o no se reabrió la terminal | Revisar el PATH y reabrir PowerShell |
| `Unknown database` al conectar | La base no existe todavía | Crearla a mano o levantar el servicio con `createDatabaseIfNotExist=true` |
| `Access denied for user 'root'` | La contraseña del `application.properties` no coincide con tu MySQL local | Ajustar la contraseña local o pasarla por variable de entorno al correr el servicio |
| `dial tcp: lookup localhost ... i/o timeout` | tbls resolviendo `localhost` por DNS externo | Usar `127.0.0.1` en vez de `localhost` en el DSN |

## Nota

Cada uno genera el DER de su propio servicio, contra su propia base local. No hace falta que las bases de todos los servicios estén levantadas al mismo tiempo ni compartir credenciales entre compañeros.
