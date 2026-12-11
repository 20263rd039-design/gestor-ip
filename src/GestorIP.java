import java.util.ArrayList;
import java.util.Scanner;

public class GestorIP {

    // Datos de cada equipo
    static class Dispositivo {
        String nombre;
        String tipo;
        String responsable;
        String info;
        String vlan = "";
        String ip = "";
    }

    static Scanner sc = new Scanner(System.in);

    // La posición 0 de los tres arreglos es la misma VLAN, la 1 igual, etc.
    static String[] vlans = {"Administracion", "Contabilidad", "Invitados"};
    static String[] redes = {"192.168.10.", "192.168.20.", "192.168.30."};
    static int[] totalIps = {10, 15, 8};

    static String[] tipos = {"Computadora", "Laptop", "Telefono", "Impresora", "Servidor"};

    static ArrayList<Dispositivo> dispositivos = new ArrayList<>();
    static ArrayList<String> reservadas = new ArrayList<>();

    // Contadores para las estadísticas
    static int registrados = 0;
    static int asignadas = 0;
    static int modificados = 0;
    static int eliminados = 0;

    // ---------- 1. Inicio y menú ----------

    public static void main(String[] args) {
        System.out.println("GESTOR DE DIRECCIONES IP");
        System.out.println("Red de la oficina");

        if (!iniciarSesion()) {
            System.out.println("Demasiados intentos, acceso denegado.");
            return;
        }
        if (leerSiNo("¿Cargar datos de ejemplo? (s/n): ")) {
            cargarEjemplo();
        }

        int opcion;
        do {
            mostrarMenu();
            opcion = leerNumero("Opción: ");
            System.out.println();

            switch (opcion) {
                case 1: registrar(); break;
                case 2: asignarIp(); break;
                case 3: verRegistros(); break;
                case 4: verPorVlan(); break;
                case 5: buscar(); break;
                case 6: modificar(); break;
                case 7: consultarIp(); break;
                case 8: mapaDeRed(); break;
                case 9: reservarIp(); break;
                case 10: eliminar(); break;
                case 0: estadisticas(); break;
                default: System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    static boolean iniciarSesion() {
        for (int intento = 1; intento <= 3; intento++) {
            System.out.println("\nInicio de sesión (intento " + intento + " de 3)");
            String usuario = leerTexto("Usuario: ");
            String clave = leerTexto("Contraseña: ");

            if (usuario.equals("admin") && clave.equals("admin123")) {
                System.out.println("\nBienvenido, Administrador");
                return true;
            }
            if (usuario.equals("soporte") && clave.equals("soporte123")) {
                System.out.println("\nBienvenido, Soporte Tecnico");
                return true;
            }
            System.out.println("Usuario o contraseña incorrectos.");
        }
        return false;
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

    static void cargarEjemplo() {
        // la .1 de cada red se aparta para la puerta de enlace
        for (String red : redes) {
            reservadas.add(red + "1");
        }

        // el número es la VLAN; -1 es sin IP
        ejemplo("PC-Admin01", "Computadora", "Laura Mendez", "Oficina gerencia", 0);
        ejemplo("Laptop-Admin02", "Laptop", "Jorge Ruiz", "Dell Latitude", 0);
        ejemplo("Imp-Admin", "Impresora", "Laura Mendez", "HP LaserJet piso 1", 0);
        ejemplo("PC-Conta01", "Computadora", "Ana Lopez", "Escritorio 3", 1);
        ejemplo("PC-Conta02", "Computadora", "Pedro Diaz", "Escritorio 4", 1);
        ejemplo("Tel-Conta", "Telefono", "Ana Lopez", "Extension 204", 1);
        ejemplo("Cel-Visita01", "Telefono", "Recepcion", "Invitado", 2);
        ejemplo("Srv-Archivos", "Servidor", "Soporte Tecnico", "Rack principal", -1);

        System.out.println("Se cargaron " + dispositivos.size() + " dispositivos.");
    }

    static void ejemplo(String nombre, String tipo, String responsable, String info, int v) {
        Dispositivo d = new Dispositivo();
        d.nombre = nombre;
        d.tipo = tipo;
        d.responsable = responsable;
        d.info = info;
        if (v >= 0) {
            d.vlan = vlans[v];
            d.ip = primeraLibre(v);
        }
        dispositivos.add(d);
    }

    // ---------- 2. Opciones del menú ----------

    static void registrar() {
        System.out.println("REGISTRAR DISPOSITIVO");
        Dispositivo d = new Dispositivo();
        d.nombre = leerNombre("Nombre (ej. PC-Conta01): ");
        if (buscarPorNombre(d.nombre) != null) {
            System.out.println("Ya existe un dispositivo con ese nombre.");
            return;
        }
        d.tipo = elegirTipo();
        d.responsable = leerResponsable("Responsable: ");
        d.info = leerInfo("Información extra (Enter para omitir): ");

        dispositivos.add(d);
        registrados++;
        System.out.println("Dispositivo registrado.");

        if (leerSiNo("¿Asignarle una IP ahora? (s/n): ")) {
            darIp(d);
        }
    }

    static void asignarIp() {
        System.out.println("ASIGNAR IP");
        Dispositivo d = pedirDispositivo();
        if (d == null) {
            return;
        }
        if (!d.ip.isEmpty()) {
            System.out.println("Ya tiene la IP " + d.ip + " en " + d.vlan + ".");
            if (!leerSiNo("¿Moverlo a otra VLAN? (s/n): ")) {
                return;
            }
        }
        darIp(d);
    }

    static void darIp(Dispositivo d) {
        int v = elegirVlan();
        String ip = primeraLibre(v);

        if (d.vlan.equals(vlans[v])) {
            System.out.println("El dispositivo ya está en esa VLAN.");
        } else if (ip == null) {
            System.out.println("Ya no hay direcciones libres en " + vlans[v] + ".");
        } else {
            d.vlan = vlans[v];
            d.ip = ip;
            asignadas++;
            System.out.println("\nIP asignada");
            System.out.println("Dispositivo: " + d.nombre);
            System.out.println("VLAN: " + d.vlan);
            System.out.println("IP: " + d.ip);
        }
    }

    static void verRegistros() {
        System.out.println("REGISTROS");
        ArrayList<Dispositivo> lista = new ArrayList<>(dispositivos);
        // se ordena por nombre
        lista.sort((a, b) -> a.nombre.compareToIgnoreCase(b.nombre));
        imprimirLista(lista);
    }

    static void verPorVlan() {
        int v = elegirVlan();
        ArrayList<Dispositivo> lista = new ArrayList<>();
        for (int i = 1; i <= totalIps[v]; i++) {
            Dispositivo d = buscarPorIp(redes[v] + i);
            if (d != null) {
                lista.add(d);
            }
        }
        System.out.println("\nVLAN " + vlans[v]);
        imprimirLista(lista);
    }

    static void buscar() {
        String texto = leerTexto("Nombre o IP: ");
        Dispositivo d = buscarPorNombre(texto);
        if (d == null) {
            d = buscarPorIp(limpiarIp(texto));
        }

        if (d == null) {
            System.out.println("No se encontró.");
        } else {
            imprimirDispositivo(d);
        }
    }

    static void modificar() {
        System.out.println("MODIFICAR DISPOSITIVO");
        Dispositivo d = pedirDispositivo();
        if (d == null) {
            return;
        }
        imprimirDispositivo(d);
        System.out.println("\n1. Nombre");
        System.out.println("2. Tipo");
        System.out.println("3. Responsable");
        System.out.println("4. Información");
        System.out.println("5. Cancelar");
        int opcion = leerRango("¿Qué quieres cambiar? ", 1, 5);

        if (opcion == 1) {
            String nuevo = leerNombre("Nuevo nombre: ");
            Dispositivo otro = buscarPorNombre(nuevo);
            if (otro != null && otro != d) {
                System.out.println("Ese nombre ya está en uso.");
                return;
            }
            d.nombre = nuevo;
        } else if (opcion == 2) {
            d.tipo = elegirTipo();
        } else if (opcion == 3) {
            d.responsable = leerResponsable("Nuevo responsable: ");
        } else if (opcion == 4) {
            d.info = leerInfo("Nueva información: ");
        } else {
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
        if (estado(ip).equals("OCUPADA")) {
            System.out.println("La usa: " + buscarPorIp(ip).nombre);
        }
    }

    static void mapaDeRed() {
        System.out.println("MAPA DE LA RED");
        for (int v = 0; v < vlans.length; v++) {
            System.out.println("\n" + vlans[v]);
            System.out.printf("%-16s %-11s %-21s %s%n", "IP", "ESTADO", "DISPOSITIVO", "RESPONSABLE");
            for (int i = 1; i <= totalIps[v]; i++) {
                String ip = redes[v] + i;
                Dispositivo d = buscarPorIp(ip);
                if (d == null) {
                    System.out.printf("%-16s %s%n", ip, estado(ip));
                } else {
                    System.out.printf("%-16s %-11s %-21s %s%n", ip, estado(ip), d.nombre, d.responsable);
                }
            }
        }
    }

    static void reservarIp() {
        String ip = leerIp("IP: ");
        if (vlanDeIp(ip) == -1) {
            System.out.println("Esa IP no es de la oficina.");
        } else if (estado(ip).equals("OCUPADA")) {
            System.out.println("No se puede, la está usando " + buscarPorIp(ip).nombre + ".");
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
        Dispositivo d = pedirDispositivo();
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
        for (Dispositivo d : dispositivos) {
            if (d.ip.isEmpty()) {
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

    // ---------- 3. Búsquedas y estado de las IP ----------

    // Regresa null si no lo encuentra
    static Dispositivo buscarPorNombre(String nombre) {
        for (Dispositivo d : dispositivos) {
            if (d.nombre.equalsIgnoreCase(nombre)) {
                return d;
            }
        }
        return null;
    }

    static Dispositivo buscarPorIp(String ip) {
        for (Dispositivo d : dispositivos) {
            if (d.ip.equals(ip)) {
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
            String ip = redes[v] + i;
            if (estado(ip).equals("LIBRE")) {
                return ip;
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

    // ---------- 4. Mostrar dispositivos ----------

    static void imprimirLista(ArrayList<Dispositivo> lista) {
        if (lista.isEmpty()) {
            System.out.println("No hay dispositivos.");
            return;
        }
        String formato = "%-21s %-16s %-21s %-15s %-15s %s%n";
        System.out.printf(formato, "NOMBRE", "TIPO", "RESPONSABLE", "VLAN", "IP", "INFO");
        for (Dispositivo d : lista) {
            if (d.ip.isEmpty()) {
                System.out.printf(formato, d.nombre, d.tipo, d.responsable, "-", "sin IP", d.info);
            } else {
                System.out.printf(formato, d.nombre, d.tipo, d.responsable, d.vlan, d.ip, d.info);
            }
        }
        System.out.println("Total: " + lista.size());
    }

    static void imprimirDispositivo(Dispositivo d) {
        System.out.println("\nNombre: " + d.nombre);
        System.out.println("Tipo: " + d.tipo);
        System.out.println("Responsable: " + d.responsable);
        if (d.ip.isEmpty()) {
            System.out.println("IP: sin asignar");
        } else {
            System.out.println("IP: " + d.ip + " (" + d.vlan + ")");
        }
        System.out.println("Información: " + d.info);
    }

    // ---------- 5. Pedir datos ----------

    // Repite la pregunta hasta que la respuesta cumpla la regla
    static String leer(String mensaje, String regla, String error) {
        System.out.print(mensaje);
        String texto = sc.nextLine().trim();
        while (!texto.matches(regla)) {
            System.out.println(error);
            System.out.print(mensaje);
            texto = sc.nextLine().trim();
        }
        return texto;
    }

    static String leerTexto(String mensaje) {
        return leer(mensaje, ".+", "No puede estar vacío.");
    }

    static String leerNombre(String mensaje) {
        return leer(mensaje, "[A-Za-z0-9_-]{2,20}", "Usa de 2 a 20 letras, números, - o _ (sin espacios).");
    }

    static String leerResponsable(String mensaje) {
        return leer(mensaje, "[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]{2,40}", "Solo letras y espacios (2 a 40).");
    }

    static String leerInfo(String mensaje) {
        String info = leer(mensaje, ".{0,60}", "Máximo 60 caracteres.");
        if (info.isEmpty()) {
            return "-";
        }
        return info;
    }

    static boolean leerSiNo(String mensaje) {
        String r = leer(mensaje, "[SsNn]|[Ss][IiÍí]|[Nn][Oo]", "Responde s o n.");
        return r.toLowerCase().startsWith("s");
    }

    static int leerNumero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Escribe un número.");
            }
        }
    }

    static int leerRango(String mensaje, int min, int max) {
        int n = leerNumero(mensaje);
        while (n < min || n > max) {
            System.out.println("Debe ser entre " + min + " y " + max + ".");
            n = leerNumero(mensaje);
        }
        return n;
    }

    static String leerIp(String mensaje) {
        String ip = limpiarIp(leerTexto(mensaje));
        while (ip == null) {
            System.out.println("IP inválida. Ejemplo: 192.168.20.5");
            ip = limpiarIp(leerTexto(mensaje));
        }
        return ip;
    }

    // Quita ceros de sobra (192.168.020.05 -> 192.168.20.5). Si no es una IP regresa null.
    static String limpiarIp(String texto) {
        if (!texto.matches("[0-9]{1,3}[.][0-9]{1,3}[.][0-9]{1,3}[.][0-9]{1,3}")) {
            return null;
        }
        String[] partes = texto.split("[.]");
        int[] n = new int[4];
        for (int i = 0; i < 4; i++) {
            n[i] = Integer.parseInt(partes[i]);
            if (n[i] > 255) {
                return null;
            }
        }
        return n[0] + "." + n[1] + "." + n[2] + "." + n[3];
    }

    static Dispositivo pedirDispositivo() {
        Dispositivo d = buscarPorNombre(leerTexto("Nombre del dispositivo: "));
        if (d == null) {
            System.out.println("No existe ese dispositivo.");
        }
        return d;
    }

    static String elegirTipo() {
        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + ". " + tipos[i]);
        }
        System.out.println("6. Otro");

        int t = leerRango("Tipo: ", 1, 6);
        if (t == 6) {
            return leer("¿Cuál? ", ".{1,15}", "Escribe de 1 a 15 caracteres.");
        }
        return tipos[t - 1];
    }

    static int elegirVlan() {
        for (int v = 0; v < vlans.length; v++) {
            System.out.println((v + 1) + ". " + vlans[v] + " (" + contar(v, "LIBRE") + " libres)");
        }
        return leerRango("VLAN: ", 1, vlans.length) - 1;
    }
}
