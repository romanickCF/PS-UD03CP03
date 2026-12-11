import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Objects;

public class ServidorMetricasUDP {
    public static void main(String[] args) {
        final int PUERTO = 7070;
        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("Servidor UDP escuchando en puerto " + PUERTO);

            byte[] buffer = new byte[1024];

            while (true) {
                DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
                socket.receive(peticion);

                String comando = new String(peticion.getData(),peticion.getOffset(), peticion.getLength()).trim();
                System.out.println("Recibido de " + peticion.getAddress() +
                        ":" + peticion.getPort() + "-> "+ comando.toUpperCase());

                String mensaje = switch (comando.toUpperCase()) {
                    case "TIME" -> OffsetDateTime.now().toString();
                    case "RAM"  -> obtenerMemoria();
                    case "PING" -> "PONG";
                    default     -> "Error: comando no reconocido '" + comando + "'";
                };


                byte[] respBytes = mensaje.getBytes();
                DatagramPacket respuestaPacket = new DatagramPacket(
                        respBytes, respBytes.length,
                        peticion.getAddress(), peticion.getPort());
                    socket.send(respuestaPacket);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    private static String obtenerMemoria() {
       
        Runtime runtime = Runtime.getRuntime();

        long memoriaLibre = runtime.freeMemory();
        long memoriaInstalada = runtime.totalMemory();

        String libreStr = Long.toString(memoriaLibre);
        String instaladaStr = Long.toString(memoriaInstalada);
      return String.format(
               "Memoria instalada: %s bytes | Memoria libre: %s bytes",
                instaladaStr,
                libreStr
        );
    }
}
