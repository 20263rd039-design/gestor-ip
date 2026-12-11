# Gestor de IP

Programa de consola en Java para administrar los dispositivos y las direcciones IP de una red de oficina dividida en VLANs.

## Funciones

- Inicio de sesión con máximo 3 intentos
- Registrar, buscar, modificar y eliminar dispositivos
- Asignar la primera IP libre de una VLAN
- Reservar o liberar direcciones IP
- Consultar el estado de una IP y ver el mapa de toda la red
- Estadísticas de uso al salir

## VLANs

| VLAN           | Rango             | Direcciones |
|----------------|-------------------|-------------|
| Administracion | 192.168.10.1 - 10 | 10          |
| Contabilidad   | 192.168.20.1 - 15 | 15          |
| Invitados      | 192.168.30.1 - 8  | 8           |

## Requisitos

- JDK 21

## Cómo ejecutarlo

Desde la terminal:

```bash
javac -encoding UTF-8 -d out src/GestorIP.java
java -cp out GestorIP
```

En IntelliJ IDEA: abrir la carpeta y ejecutar `src/GestorIP.java`.

## Usuarios de prueba

| Usuario   | Contraseña   |
|-----------|--------------|
| `admin`   | `admin123`   |
| `soporte` | `soporte123` |

## Ejemplo

```
MAPA DE LA RED

Administracion
IP               ESTADO      DISPOSITIVO           RESPONSABLE
192.168.10.1     RESERVADA
192.168.10.2     OCUPADA     PC-Admin01            Laura Mendez
192.168.10.3     OCUPADA     Laptop-Admin02        Jorge Ruiz
192.168.10.4     OCUPADA     Imp-Admin             Laura Mendez
192.168.10.5     LIBRE
```

## Limitaciones

- Los datos no se guardan: se pierden al cerrar el programa.
- Los usuarios y contraseñas están escritos en el código y solo sirven de prueba.
