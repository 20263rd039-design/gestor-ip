import java.util.ArrayList;
import java.util.Scanner;

public class GestorIP {

    static class Dispositivo {
        String nombre, tipo, responsable, info;
        String vlan = "";
        String ip = "";
    }

    static Scanner sc = new Scanner(System.in);

    static String[] vlans = {"Administracion", "Contabilidad", "Invitados"};
    static String[] redes = {"192.168.10.", "192.168.20.", "192.168.30."};
    static int[] totalIps = {10, 15, 8};
    static String[] tipos = {"Computadora", "Laptop", "Telefono", "Impresora", "Servidor", "Otro"};

    static ArrayList<Dispositivo> dispositivos = new ArrayList<>();
    static ArrayList<String> reservadas = new ArrayList<>();

    static int registrados = 0, asignadas = 0, modificados = 0, eliminados = 0;

    public static void main(String[] args) {
        System.out.println("GESTOR DE DIRECCIONES IP");
        if (!iniciarSesion()) {
            System.out.println("Demasiados intentos, acceso denegado.");
            return;
        }
        if (leerSiNo("¿Cargar datos de ejemplo? (s/n): ")) {
            cargarEjemplo();
        }

        int opcion;
        do {
            System.out.println("\n--- MENÚ ---");
            System.out.println("1. Registrar dispositivo");
            System.out.println("2. Asignar IP");
            System.out.println("3. Ver todos los registros");
            System.out.println("4. Ver dispositivos de una VLAN");
            System.out.println("5. Buscar por nombre o IP");
            System.out.println("6. Modificar dispositivo");
            System.out.println("7. Consultar una IP");
            System.out.println("8. Mapa de la red");
            System.out.println("9. Reservar o liberar una IP");
            System.out.println("10. Eliminar dispositivo");
            System.out.println("0. Salir");
            opcion = leerNumero("Opción: ", 0, 10);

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
            }
        } while (opcion != 0);
        estadisticas();
    }

    static boolean iniciarSesion() {
        for (int i = 1; i <= 3; i++) {
            System.out.println("\nIntento " + i + " de 3");
            String usuario = leer("Usuario: ");
            String clave = leer("Contraseña: ");
            if (usuario.equals("admin") && clave.equals("admin123")) {
                System.out.println("Bienvenido, Administrador");
                return true;
            }
            if (usuario.equals("soporte") && clave.equals("soporte123")) {
                System.out.println("Bienvenido, Soporte Tecnico");
                return true;
            }
            System.out.println("Usuario o contraseña incorrectos.");
        }
        return false;
    }

    static void cargarEjemplo() {
        // la .1 es la puerta de enlace
        for (String red : redes) {
            reservadas.add(red + "1");
        }
        ponerIp(agregar("PC-Admin01", "Computadora", "Laura Mendez", "Oficina gerencia"), 0);
        ponerIp(agregar("Laptop-Admin02", "Laptop", "Jorge Ruiz", "Dell Latitude"), 0);
        ponerIp(agregar("Imp-Admin", "Impresora", "Laura Mendez", "HP LaserJet piso 1"), 0);
        ponerIp(agregar("PC-Conta01", "Computadora", "Ana Lopez", "Escritorio 3"), 1);
        ponerIp(agregar("PC-Conta02", "Computadora", "Pedro Diaz", "Escritorio 4"), 1);
        ponerIp(agregar("Tel-Conta", "Telefono", "Ana Lopez", "Extension 204"), 1);
        ponerIp(agregar("Cel-Visita01", "Telefono", "Recepcion", "Invitado"), 2);
        agregar("Srv-Archivos", "Servidor", "Soporte Tecnico", "Rack principal");
        System.out.println("Se cargaron " + dispositivos.size() + " dispositivos.");
    }

    static Dispositivo agregar(String nombre, String tipo, String responsable, String info) {
        Dispositivo d = new Dispositivo();
        d.nombre = nombre;
        d.tipo = tipo;
        d.responsable = responsable;
        d.info = info;
        dispositivos.add(d);
        return d;
    }

    static void ponerIp(Dispositivo d, int v) {
        d.ip = primeraLibre(v);
        d.vlan = vlans[v];
    }

    static void registrar() {
        String nombre = leerNombre();
        if (buscarPorNombre(nombre) != null) {
            System.out.println("Ya existe un dispositivo con ese nombre.");
            return;
        }
        String tipo = elegirTipo();
        String responsable = leerResponsable();
        String info = leerInfo();
        Dispositivo d = agregar(nombre, tipo, responsable, info);
        registrados++;
        System.out.println("Dispositivo registrado.");
        if (leerSiNo("¿Asignarle una IP ahora? (s/n): ")) {
            darIp(d);
        }
    }

    static void asignarIp() {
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
        if (d.vlan.equals(vlans[v])) {
            System.out.println("El dispositivo ya está en esa VLAN.");
        } else if (primeraLibre(v) == null) {
            System.out.println("Ya no hay direcciones libres en " + vlans[v] + ".");
        } else {
            ponerIp(d, v);
            asignadas++;
            System.out.println("IP asignada: " + d.ip + " (" + d.vlan + ")");
        }
    }

    static void verRegistros() {
        ArrayList<Dispositivo> lista = new ArrayList<>(dispositivos);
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
        imprimirLista(lista);
    }

    static void imprimirLista(ArrayList<Dispositivo> lista) {
        String formato = "%-21s %-16s %-21s %-15s %-15s %s%n";
        System.out.printf(formato, "NOMBRE", "TIPO", "RESPONSABLE", "VLAN", "IP", "INFO");
        for (Dispositivo d : lista) {
            System.out.printf(formato, d.nombre, d.tipo, d.responsable, d.vlan, d.ip, d.info);
        }
        System.out.println("Total: " + lista.size());
    }

    static void imprimir(Dispositivo d) {
        System.out.println("Nombre: " + d.nombre);
        System.out.println("Tipo: " + d.tipo);
        System.out.println("Responsable: " + d.responsable);
        System.out.println("VLAN: " + d.vlan);
        System.out.println("IP: " + d.ip);
        System.out.println("Información: " + d.info);
    }

    static void buscar() {
        String texto = leer("Nombre o IP: ");
        Dispositivo d = buscarPorNombre(texto);
        if (d == null) {
            d = buscarPorIp(texto);
        }
        if (d == null) {
            System.out.println("No se encontró.");
        } else {
            imprimir(d);
        }
    }

    static void modificar() {
        Dispositivo d = pedirDispositivo();
        if (d == null) {
            return;
        }
        imprimir(d);
        System.out.println("\n1. Nombre\n2. Tipo\n3. Responsable\n4. Información\n5. Cancelar");
        int opcion = leerNumero("¿Qué quieres cambiar? ", 1, 5);

        if (opcion == 5) {
            return;
        }
        if (opcion == 1) {
            String nuevo = leerNombre();
            Dispositivo otro = buscarPorNombre(nuevo);
            if (otro != null && otro != d) {
                System.out.println("Ese nombre ya está en uso.");
                return;
            }
            d.nombre = nuevo;
        } else if (opcion == 2) {
            d.tipo = elegirTipo();
        } else if (opcion == 3) {
            d.responsable = leerResponsable();
        } else {
            d.info = leerInfo();
        }
        modificados++;
        System.out.println("Datos actualizados.");
    }

    static void consultarIp() {
        String ip = leer("IP a consultar: ");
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
        for (int v = 0; v < vlans.length; v++) {
            System.out.println("\n" + vlans[v]);
            for (int i = 1; i <= totalIps[v]; i++) {
                String ip = redes[v] + i;
                String usa = "";
                if (buscarPorIp(ip) != null) {
                    usa = buscarPorIp(ip).nombre + " - " + buscarPorIp(ip).responsable;
                }
                System.out.printf("%-16s %-11s %s%n", ip, estado(ip), usa);
            }
        }
    }

    static void reservarIp() {
        String ip = leer("IP: ");
        if (vlanDeIp(ip) == -1) {
            System.out.println("Esa IP no es de la oficina.");
        } else if (estado(ip).equals("OCUPADA")) {
            System.out.println("No se puede, la está usando " + buscarPorIp(ip).nombre + ".");
        } else if (reservadas.contains(ip)) {
            reservadas.remove(ip);
            System.out.println("Se quitó la reserva de " + ip);
        } else {
            reservadas.add(ip);
            System.out.println(ip + " quedó reservada.");
        }
    }

    static void eliminar() {
        Dispositivo d = pedirDispositivo();
        if (d == null) {
            return;
        }
        imprimir(d);
        if (leerSiNo("¿Seguro que quieres eliminarlo? (s/n): ")) {
            dispositivos.remove(d);
            eliminados++;
            System.out.println("Dispositivo eliminado.");
        }
    }

    static void estadisticas() {
        System.out.println("\nESTADÍSTICAS");
        for (int v = 0; v < vlans.length; v++) {
            int ocupadas = contar(v, "OCUPADA");
            System.out.println(vlans[v] + ": " + ocupadas + " de " + totalIps[v] + " ocupadas ("
                    + ocupadas * 100 / totalIps[v] + "%), " + contar(v, "RESERVADA") + " reservadas");
        }
        int sinIp = 0;
        for (Dispositivo d : dispositivos) {
            if (d.ip.isEmpty()) {
                sinIp++;
            }
        }
        System.out.println("Dispositivos: " + dispositivos.size() + " (" + sinIp + " sin IP)");
        System.out.println("Registrados: " + registrados + ", IPs asignadas: " + asignadas
                + ", modificados: " + modificados + ", eliminados: " + eliminados);
    }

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

    static Dispositivo pedirDispositivo() {
        Dispositivo d = buscarPorNombre(leer("Nombre del dispositivo: "));
        if (d == null) {
            System.out.println("No existe ese dispositivo.");
        }
        return d;
    }

    static String elegirTipo() {
        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + ". " + tipos[i]);
        }
        int t = leerNumero("Tipo: ", 1, tipos.length);
        if (t == tipos.length) {
            return leerValido("¿Cuál? ", ".{1,15}", "Máximo 15 caracteres.");
        }
        return tipos[t - 1];
    }

    static int elegirVlan() {
        for (int v = 0; v < vlans.length; v++) {
            System.out.println((v + 1) + ". " + vlans[v] + " (" + contar(v, "LIBRE") + " libres)");
        }
        return leerNumero("VLAN: ", 1, vlans.length) - 1;
    }

    // repite la pregunta hasta que la respuesta cumpla la regla
    static String leerValido(String mensaje, String regla, String error) {
        System.out.print(mensaje);
        String texto = sc.nextLine().trim();
        while (!texto.matches(regla)) {
            System.out.println(error);
            System.out.print(mensaje);
            texto = sc.nextLine().trim();
        }
        return texto;
    }

    static String leer(String mensaje) {
        return leerValido(mensaje, ".+", "No puede estar vacío.");
    }

    static String leerNombre() {
        return leerValido("Nombre: ", "[A-Za-z0-9_-]{2,20}", "De 2 a 20 letras, números, - o _ (sin espacios).");
    }

    static String leerResponsable() {
        return leerValido("Responsable: ", "[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]{2,40}", "Solo letras y espacios (2 a 40).");
    }

    static String leerInfo() {
        return leerValido("Información (Enter para omitir): ", ".{0,60}", "Máximo 60 caracteres.");
    }

    static boolean leerSiNo(String mensaje) {
        String r = leerValido(mensaje, "(?i)s|si|sí|n|no", "Responde s o n.");
        return r.toLowerCase().startsWith("s");
    }

    static int leerNumero(String mensaje, int min, int max) {
        while (true) {
            try {
                int n = Integer.parseInt(leer(mensaje));
                if (n >= min && n <= max) {
                    return n;
                }
                System.out.println("Debe ser entre " + min + " y " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Escribe un número.");
            }
        }
    }
}
