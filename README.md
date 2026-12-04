# Log Sentinel

Aplicación de escritorio en Java + Swing que abre un archivo de registros, los muestra en una tabla,
cuenta los inicios de sesión fallidos y avisa de patrones sospechosos.

## Formato
Cada línea tiene cuatro campos separados por `|`:

    2026-10-19 08:15:00|192.168.1.20|admin|LOGIN_FAILED

Las líneas con otro formato se cuentan como inválidas.

## Avisos
- 5 o más `LOGIN_FAILED` desde la misma IP → posible fuerza bruta.
- 3 o más `LOGIN_FAILED` con `admin` o `root` → cuenta importante.

Son orientativos: no confirman que exista un ataque.

## Ejecutar
Con Maven:

    mvn package
    java -jar target/log-sentinel-1.0.0.jar

Sin Maven (Windows, PowerShell):

    javac -encoding UTF-8 -d out (Get-ChildItem src -Filter *.java).FullName
    java -cp out Main

## Carpetas
- `src/` código de la aplicación
- `test/` pruebas JUnit
- `samples/` archivos de ejemplo para probar
