import java.util.ArrayList;
import java.util.Scanner;

public class GestorIP {

    static Scanner sc = new Scanner(System.in);

    // Cada dispositivo es un String[] y estas son sus posiciones
    static final int NOMBRE = 0;
    static final int TIPO = 1;
    static final int RESPONSABLE = 2;
    static final int INFO = 3;
    static final int VLAN = 4;
    static final int IP = 5;

    // La posición 0 de los tres arreglos es la misma VLAN, la 1 igual, etc.
    static String[] vlans = {"Administracion", "Contabilidad", "Invitados"};
    static String[] redes = {"192.168.10.", "192.168.20.", "192.168.30."};
    static int[] totalIps = {10, 15, 8};

    static String[][] usuarios = {
            {"admin", "admin123", "Administrador"},
            {"soporte", "soporte123", "Soporte Tecnico"}
    };

    static String[] tipos = {"Computadora", "Laptop", "Telefono", "Impresora", "Servidor"};

    static ArrayList<String[]> dispositivos = new ArrayList<>();
    static ArrayList<String> reservadas = new ArrayList<>();

    static int registrados = 0;
    static int asignadas = 0;
    static int modificados = 0;
    static int eliminados = 0;

    public static void main(String[] args) {
        System.out.println("GESTOR DE DIRECCIONES IP");
        System.out.println("Red de la oficina");

        String usuario = iniciarSesion();
        if (usuario == null) {
            System.out.println("Demasiados intentos, acceso denegado.");
            return;
        }
        System.out.println("\nBienvenido, " + usuario);

        if (leerSiNo("¿Cargar datos de ejemplo? (s/n): ")) {
            cargarEjemplo();
        }

        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Opción: ");
            System.out.println();

            switch (opcion) {
                case 1:
                    registrarDispositivo();
                    break;
                case 2:
                    asignarIp();
                    break;
                case 3:
                    verRegistros();
                    break;
                case 4:
                    verPorVlan();
                    break;
                case 5:
                    buscar();
                    break;
                case 6:
                    modificar();
                    break;
                case 7:
                    consultarIp();
                    break;
                case 8:
                    mapaDeRed();
                    break;
                case 9:
                    reservarIp();
                    break;
                case 10:
                    eliminar();
                    break;
                case 0:
                    estadisticas();
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    static void mostrarMenu() {
        System.out.println("\n--- MENÚ ---");
        System.out.println(" 1. Registrar dispositivo");
        System.out.println(" 2. Asignar IP");
        System.out.println(" 3. Ver todos los registros");
        System.out.println(" 4. Ver dispositivos de una VLAN");
        System.out.println(" 5. Buscar por nombre o IP");
        System.out.println(" 6. Modificar dispositivo");
        System.out.println(" 7. Consultar una IP");
        System.out.println(" 8. Mapa de la red");
        System.out.println(" 9. Reservar o liberar una IP");
        System.out.println("10. Eliminar dispositivo");
        System.out.println(" 0. Salir");
    }

    static String iniciarSesion() {
        for (int intento = 1; intento <= 3; intento++) {
            System.out.println("\nInicio de sesión (intento " + intento + " de 3)");
            String user = leerTexto("Usuario: ");
            String pass = leerTexto("Contraseña: ");

            for (String[] u : usuarios) {
                if (u[0].equals(user) && u[1].equals(pass)) {
                    return u[2];
                }
            }
            System.out.println("Usuario o contraseña incorrectos.");
        }
        return null;
    }

    static void cargarEjemplo() {
        // la .1 de cada red se aparta para la puerta de enlace
        for (String red : redes) {
            reservadas.add(red + "1");
        }

        agregarEjemplo("PC-Admin01", "Computadora", "Laura Mendez", "Oficina gerencia", 0);
        agregarEjemplo("Laptop-Admin02", "Laptop", "Jorge Ruiz", "Dell Latitude", 0);
        agregarEjemplo("Imp-Admin", "Impresora", "Laura Mendez", "HP LaserJet piso 1", 0);
        agregarEjemplo("PC-Conta01", "Computadora", "Ana Lopez", "Escritorio 3", 1);
        agregarEjemplo("PC-Conta02", "Computadora", "Pedro Diaz", "Escritorio 4", 1);
        agregarEjemplo("Tel-Conta", "Telefono", "Ana Lopez", "Extension 204", 1);
        agregarEjemplo("Cel-Visita01", "Telefono", "Recepcion", "Invitado", 2);
        agregarEjemplo("Srv-Archivos", "Servidor", "Soporte Tecnico", "Rack principal", -1);

        System.out.println("Se cargaron " + dispositivos.size() + " dispositivos.");
    }

    // Con vlan = -1 el dispositivo se queda sin IP
    static void agregarEjemplo(String nombre, String tipo, String responsable, String info, int vlan) {
        String[] d = {nombre, tipo, responsable, info, "", ""};
        dispositivos.add(d);
        if (vlan >= 0) {
            d[VLAN] = vlans[vlan];
            d[IP] = primeraLibre(vlan);
        }
    }

    // ---------- Opciones del menú ----------

    static void registrarDispositivo() {
        System.out.println("REGISTRAR DISPOSITIVO");
        String nombre = leerNombre("Nombre (ej. PC-Conta01): ");
        if (buscarPorNombre(nombre) != null) {
            System.out.println("Ya existe un dispositivo con ese nombre.");
            return;
        }

        String tipo = elegirTipo();
        String responsable = leerResponsable("Responsable: ");
        String info = leerInfo("Información extra (Enter para omitir): ");

        String[] d = {nombre, tipo, responsable, info, "", ""};
        dispositivos.add(d);
        registrados++;
        System.out.println("Dispositivo registrado.");

        if (leerSiNo("¿Asignarle una IP ahora? (s/n): ")) {
            darIp(d);
        }
    }

    static void asignarIp() {
        System.out.println("ASIGNAR IP");
        String[] d = pedirDispositivo();
        if (d == null) {
            return;
        }
        if (!d[IP].isEmpty()) {
            System.out.println("Ya tiene la IP " + d[IP] + " en " + d[VLAN] + ".");
            if (!leerSiNo("¿Moverlo a otra VLAN? (s/n): ")) {
                return;
            }
        }
        darIp(d);
    }

    static void darIp(String[] d) {
        int v = elegirVlan();
        if (d[VLAN].equals(vlans[v])) {
            System.out.println("El dispositivo ya está en esa VLAN.");
            return;
        }

        String ip = primeraLibre(v);
        if (ip == null) {
            System.out.println("Ya no hay direcciones libres en " + vlans[v] + ".");
            return;
        }

        // Si tenía otra IP se libera sola, porque aquí se reemplaza
        d[VLAN] = vlans[v];
        d[IP] = ip;
        asignadas++;

        System.out.println("\nIP asignada");
        System.out.println("Dispositivo: " + d[NOMBRE]);
        System.out.println("VLAN: " + d[VLAN]);
        System.out.println("IP: " + d[IP]);
    }

    static void verRegistros() {
        System.out.println("REGISTROS");
        ArrayList<String[]> lista = new ArrayList<>(dispositivos);
        lista.sort((a, b) -> a[NOMBRE].compareToIgnoreCase(b[NOMBRE]));
        imprimirLista(lista);
    }

    static void verPorVlan() {
        int v = elegirVlan();
        ArrayList<String[]> lista = new ArrayList<>();
        for (int i = 1; i <= totalIps[v]; i++) {
            String[] d = buscarPorIp(redes[v] + i);
            if (d != null) {
                lista.add(d);
            }
        }
        System.out.println("\nVLAN " + vlans[v]);
        imprimirLista(lista);
    }

    static void buscar() {
        String texto = leerTexto("Nombre o IP: ");
        String ip = limpiarIp(texto);

        String[] d;
        if (ip != null) {
            d = buscarPorIp(ip);
        } else {
            d = buscarPorNombre(texto);
        }

        if (d == null) {
            System.out.println("No se encontró.");
        } else {
            imprimirDispositivo(d);
        }
    }

    static void modificar() {
        System.out.println("MODIFICAR DISPOSITIVO");
        String[] d = pedirDispositivo();
        if (d == null) {
            return;
        }
        imprimirDispositivo(d);
        System.out.println("\n1. Nombre");
        System.out.println("2. Tipo");
        System.out.println("3. Responsable");
        System.out.println("4. Información");
        System.out.println("5. Cancelar");

        switch (leerRango("¿Qué quieres cambiar? ", 1, 5)) {
            case 1:
                String nuevo = leerNombre("Nuevo nombre: ");
                String[] otro = buscarPorNombre(nuevo);
                if (otro != null && otro != d) {
                    System.out.println("Ese nombre ya está en uso.");
                    return;
                }
                d[NOMBRE] = nuevo;
                break;
            case 2:
                d[TIPO] = elegirTipo();
                break;
            case 3:
                d[RESPONSABLE] = leerResponsable("Nuevo responsable: ");
                break;
            case 4:
                d[INFO] = leerInfo("Nueva información: ");
                break;
            default:
                System.out.println("Sin cambios.");
                return;
        }
        modificados++;
        System.out.println("Datos actualizados.");
    }

    static void consultarIp() {
        String ip = leerIp("IP a consultar: ");
        int v = vlanDeIp(ip);
        if (v == -1) {
            System.out.println("Esa IP no es de la oficina.");
            return;
        }
        System.out.println("VLAN: " + vlans[v]);
        System.out.println("Estado: " + estado(ip));
        String[] d = buscarPorIp(ip);
        if (d != null) {
            System.out.println("La usa: " + d[NOMBRE]);
        }
    }

    static void mapaDeRed() {
        System.out.println("MAPA DE LA RED");
        for (int v = 0; v < vlans.length; v++) {
            System.out.println("\n" + vlans[v]);
            System.out.printf("%-16s %-11s %-21s %s%n", "IP", "ESTADO", "DISPOSITIVO", "RESPONSABLE");
            for (int i = 1; i <= totalIps[v]; i++) {
                String ip = redes[v] + i;
                String[] d = buscarPorIp(ip);
                if (d == null) {
                    System.out.printf("%-16s %s%n", ip, estado(ip));
                } else {
                    System.out.printf("%-16s %-11s %-21s %s%n", ip, estado(ip), d[NOMBRE], d[RESPONSABLE]);
                }
            }
        }
    }

    static void reservarIp() {
        String ip = leerIp("IP: ");
        if (vlanDeIp(ip) == -1) {
            System.out.println("Esa IP no es de la oficina.");
        } else if (estado(ip).equals("OCUPADA")) {
            System.out.println("No se puede, la está usando " + buscarPorIp(ip)[NOMBRE] + ".");
        } else if (estado(ip).equals("RESERVADA")) {
            reservadas.remove(ip);
            System.out.println("Se quitó la reserva de " + ip);
        } else {
            reservadas.add(ip);
            System.out.println(ip + " quedó reservada.");
        }
    }

    static void eliminar() {
        System.out.println("ELIMINAR DISPOSITIVO");
        String[] d = pedirDispositivo();
        if (d == null) {
            return;
        }
        imprimirDispositivo(d);
        if (leerSiNo("¿Seguro que quieres eliminarlo? (s/n): ")) {
            dispositivos.remove(d);
            eliminados++;
            System.out.println("Dispositivo eliminado.");
        }
    }

    static void estadisticas() {
        System.out.println("ESTADÍSTICAS");
        for (int v = 0; v < vlans.length; v++) {
            int ocupadas = contar(v, "OCUPADA");
            int porcentaje = ocupadas * 100 / totalIps[v];
            System.out.println(vlans[v] + ": " + ocupadas + " de " + totalIps[v] + " IPs ocupadas (" + porcentaje + "%), "
                    + contar(v, "RESERVADA") + " reservadas");
        }

        int sinIp = 0;
        for (String[] d : dispositivos) {
            if (d[IP].isEmpty()) {
                sinIp++;
            }
        }
        System.out.println("\nDispositivos: " + dispositivos.size() + " (" + sinIp + " sin IP)");
        System.out.println("\nEn esta sesión:");
        System.out.println("Registrados: " + registrados);
        System.out.println("IPs asignadas: " + asignadas);
        System.out.println("Modificados: " + modificados);
        System.out.println("Eliminados: " + eliminados);
        System.out.println("\nHasta luego.");
    }

    // ---------- Búsquedas y estado de las IPs ----------

    static String[] buscarPorNombre(String nombre) {
        for (String[] d : dispositivos) {
            if (d[NOMBRE].equalsIgnoreCase(nombre)) {
                return d;
            }
        }
        return null;
    }

    static String[] buscarPorIp(String ip) {
        for (String[] d : dispositivos) {
            if (d[IP].equals(ip)) {
                return d;
            }
        }
        return null;
    }

    static String estado(String ip) {
        if (buscarPorIp(ip) != null) {
            return "OCUPADA";
        }
        if (reservadas.contains(ip)) {
            return "RESERVADA";
        }
        return "LIBRE";
    }

    static String primeraLibre(int v) {
        for (int i = 1; i <= totalIps[v]; i++) {
            if (estado(redes[v] + i).equals("LIBRE")) {
                return redes[v] + i;
            }
        }
        return null;
    }

    static int contar(int v, String buscado) {
        int total = 0;
        for (int i = 1; i <= totalIps[v]; i++) {
            if (estado(redes[v] + i).equals(buscado)) {
                total++;
            }
        }
        return total;
    }

    // Regresa -1 si la IP no está en ninguna VLAN
    static int vlanDeIp(String ip) {
        for (int v = 0; v < vlans.length; v++) {
            for (int i = 1; i <= totalIps[v]; i++) {
                if (ip.equals(redes[v] + i)) {
                    return v;
                }
            }
        }
        return -1;
    }

    // ---------- Mostrar dispositivos ----------

    static void imprimirLista(ArrayList<String[]> lista) {
        if (lista.isEmpty()) {
            System.out.println("No hay dispositivos.");
            return;
        }
        String formato = "%-21s %-16s %-21s %-15s %-15s %s%n";
        System.out.printf(formato, "NOMBRE", "TIPO", "RESPONSABLE", "VLAN", "IP", "INFO");
        for (String[] d : lista) {
            String vlan = d[VLAN];
            String ip = d[IP];
            if (ip.isEmpty()) {
                vlan = "-";
                ip = "sin IP";
            }
            System.out.printf(formato, d[NOMBRE], d[TIPO], d[RESPONSABLE], vlan, ip, d[INFO]);
        }
        System.out.println("Total: " + lista.size());
    }

    static void imprimirDispositivo(String[] d) {
        System.out.println("\nNombre: " + d[NOMBRE]);
        System.out.println("Tipo: " + d[TIPO]);
        System.out.println("Responsable: " + d[RESPONSABLE]);
        if (d[IP].isEmpty()) {
            System.out.println("IP: sin asignar");
        } else {
            System.out.println("IP: " + d[IP] + " (" + d[VLAN] + ")");
        }
        System.out.println("Información: " + d[INFO]);
    }

    // ---------- Pedir datos ----------

    static String[] pedirDispositivo() {
        String[] d = buscarPorNombre(leerTexto("Nombre del dispositivo: "));
        if (d == null) {
            System.out.println("No existe ese dispositivo.");
        }
        return d;
    }

    static String elegirTipo() {
        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + ". " + tipos[i]);
        }
        int otro = tipos.length + 1;
        System.out.println(otro + ". Otro");

        int t = leerRango("Tipo: ", 1, otro);
        if (t == otro) {
            String tipo = leerTexto("¿Cuál? ");
            while (tipo.length() > 15) {
                tipo = leerTexto("Máximo 15 caracteres: ");
            }
            return tipo;
        }
        return tipos[t - 1];
    }

    static int elegirVlan() {
        for (int v = 0; v < vlans.length; v++) {
            System.out.println((v + 1) + ". " + vlans[v] + " (" + contar(v, "LIBRE") + " libres)");
        }
        return leerRango("VLAN: ", 1, vlans.length) - 1;
    }

    static String leerLinea(String mensaje) {
        System.out.print(mensaje);
        if (!sc.hasNextLine()) {
            System.exit(0);
        }
        return sc.nextLine().trim();
    }

    static String leerTexto(String mensaje) {
        String texto = leerLinea(mensaje);
        while (texto.isEmpty()) {
            System.out.println("No puede estar vacío.");
            texto = leerLinea(mensaje);
        }
        return texto;
    }

    static int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Escribe un número.");
            }
        }
    }

    static int leerRango(String mensaje, int min, int max) {
        int n = leerEntero(mensaje);
        while (n < min || n > max) {
            System.out.println("Debe ser entre " + min + " y " + max + ".");
            n = leerEntero(mensaje);
        }
        return n;
    }

    static boolean leerSiNo(String mensaje) {
        while (true) {
            String r = leerTexto(mensaje).toLowerCase();
            if (r.equals("s") || r.equals("si") || r.equals("sí")) {
                return true;
            }
            if (r.equals("n") || r.equals("no")) {
                return false;
            }
            System.out.println("Responde s o n.");
        }
    }

    // Letras, números, guion y guion bajo, de 2 a 20
    static String leerNombre(String mensaje) {
        String nombre = leerTexto(mensaje);
        while (!nombre.matches("[A-Za-z0-9_-]{2,20}")) {
            System.out.println("Usa de 2 a 20 letras, números, - o _ (sin espacios).");
            nombre = leerTexto(mensaje);
        }
        return nombre;
    }

    static String leerResponsable(String mensaje) {
        String nombre = leerTexto(mensaje);
        while (!nombre.matches("[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]{2,40}")) {
            System.out.println("Solo letras y espacios (2 a 40).");
            nombre = leerTexto(mensaje);
        }
        return nombre;
    }

    static String leerInfo(String mensaje) {
        String info = leerLinea(mensaje);
        while (info.length() > 60) {
            System.out.println("Máximo 60 caracteres.");
            info = leerLinea(mensaje);
        }
        if (info.isEmpty()) {
            return "-";
        }
        return info;
    }

    static String leerIp(String mensaje) {
        String ip = limpiarIp(leerTexto(mensaje));
        while (ip == null) {
            System.out.println("IP inválida. Ejemplo: 192.168.20.5");
            ip = limpiarIp(leerTexto(mensaje));
        }
        return ip;
    }

    // Quita ceros a la izquierda (192.168.020.05 -> 192.168.20.5). Si no es una IP regresa null.
    static String limpiarIp(String texto) {
        // el -1 es para que split no ignore un punto al final
        String[] partes = texto.split("\\.", -1);
        if (partes.length != 4) {
            return null;
        }
        String ip = "";
        for (int i = 0; i < 4; i++) {
            if (!partes[i].matches("[0-9]{1,3}") || Integer.parseInt(partes[i]) > 255) {
                return null;
            }
            if (i > 0) {
                ip += ".";
            }
            ip += Integer.parseInt(partes[i]);
        }
        return ip;
    }
}
