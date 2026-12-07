import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class ClienteMetricasUDP {
    public static void main(String[] args){
        final String HOST = "localhost";
        final int PUERTO = 7070;

        try(DatagramSocket socket = new DatagramSocket();
            BufferedReader teclado = new BufferedReader(
                    new InputStreamReader(System.in))){

        InetAddress direccion = InetAddress.getByName(HOST);
        byte[] buffer = new byte[1024];

        String linea;
        System.out.println("Comandos: TIME, RAM, PING, SALIR");
        while ((linea = teclado.readLine()) != null){
            if(linea.equalsIgnoreCase("SALIR")) break;

            byte[] datos = linea.getBytes();
            DatagramPacket paquete = new DatagramPacket(
                    datos,datos.length,direccion,PUERTO);
            socket.send(paquete);

            DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
            socket.receive(respuesta);
            String texto = new String(respuesta.getData(),0,respuesta.getLength());
            System.out.println("Servidor: "+ texto );

        }

        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
