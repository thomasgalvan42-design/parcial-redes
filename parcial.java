import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Scanner;

class practico {

    private String ip;
    private String mac;

    public practico(String ip, String mac) {
        this.ip = ip;
        this.mac = mac;
    }

    public String getIp() {
        return ip;
    }

    public String getMac() {
        return mac;
    }

    @Override
    public String toString() {
        return "IP: " + ip + " | MAC: " + mac;
    }
}

class Escaner {

    private ArrayList<practico> dispositivos = new ArrayList<>();

    public void escanear(String red) {

        System.out.println("Escaneando la red...\n");

        for (int i = 1; i <= 254; i++) {

            String ip = red + i;

            try {

                Process ping = Runtime.getRuntime().exec("ping -n 1 " + ip);

                BufferedReader br = new BufferedReader(
                        new InputStreamReader(ping.getInputStream()));

                String linea;
                boolean activo = false;

                while ((linea = br.readLine()) != null) {

                    if (linea.contains("TTL=") || linea.contains("ttl=")) {
                        activo = true;
                        break;
                    }
                }

                ping.waitFor();

                if (activo) {

                    Thread.sleep(100);

                    String mac = obtenerMAC(ip);

                    dispositivos.add(new practico(ip, mac));

                    System.out.println("Encontrado -> " + ip + " | MAC: " + mac);
                }

            } catch (Exception e) {

                System.out.println("Error con " + ip);

            }

        }

    }

    private String obtenerMAC(String ip) {

        try {

            Process arp = Runtime.getRuntime().exec("arp -a");

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(arp.getInputStream()));

            String linea;

            while ((linea = br.readLine()) != null) {

                if (linea.contains(ip)) {

                    String[] datos = linea.trim().split("\\s+");

                    if (datos.length >= 2) {
                        return datos[1];
                    }

                }

            }

        } catch (Exception e) {
        }

        return "No encontrada";
    }

    public void mostrarResultados() {

        System.out.println("\n===== RESULTADOS =====");

        for (practico d : dispositivos) {

            System.out.println(d);

        }

        System.out.println("\nEquipos encontrados: " + dispositivos.size());

    }

}

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("===== ESCANER DE RED =====");

        System.out.print("Ingrese la red (ej: 192.168.1.): ");

        String red = sc.nextLine();

        Escaner escaner = new Escaner();

        escaner.escanear(red);

        escaner.mostrarResultados();

        sc.close();
    }

}