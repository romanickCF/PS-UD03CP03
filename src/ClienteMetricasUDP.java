import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public class ClienteMetricasUDP {
    public static void main(String[] args){
        final String HOST = "localhost";
        final int PUERTO = 7070;
        final int TIMEOUT_MS = 3000;
        final Set<String> COMANDOS_VALIDOS = Set.of("TIME", "RAM", "PING");

        try(DatagramSocket socket = new DatagramSocket();
            BufferedReader teclado = new BufferedReader(
                    new InputStreamReader(System.in))){

            socket.setSoTimeout(TIMEOUT_MS);

        InetAddress direccion = InetAddress.getByName(HOST);
        byte[] buffer = new byte[1024];

            System.out.println("Cliente UDP de métricas. Servidor: " + HOST + ":" + PUERTO);
            System.out.println("Comandos: TIME, RAM, PING, SALIR");

        String linea;

            while (true) {
                System.out.print("Comando> ");
                linea = teclado.readLine();
                if (linea == null) break;

                String comando = linea.trim().toUpperCase();
                if (comando.isEmpty()) continue;
                if (comando.equals("SALIR")) break;

                if (!COMANDOS_VALIDOS.contains(comando)) {
                    System.out.println("Comando no válido. Usa: TIME, RAM, PING o SALIR");
                    continue;
                }

            byte[] datos = comando.getBytes(StandardCharsets.UTF_8);
            DatagramPacket paquete = new DatagramPacket(
                    datos,datos.length,direccion,PUERTO);
            socket.send(paquete);
                System.out.println("Petición enviada: " + comando);


            DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
            try {
                socket.receive(respuesta);
                String texto = new String(respuesta.getData(),respuesta.getOffset(),respuesta.getLength(),StandardCharsets.UTF_8);
                System.out.println("Respuesta: "+ texto );
            }catch (SocketTimeoutException e) {
                System.out.println("Error: Paquete UDP perdido o servidor inalcanzable");
            }
        }
            System.out.println("Cliente finalizado");

        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
