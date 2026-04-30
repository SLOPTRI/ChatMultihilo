import java.io.*;
import java.net.Socket;

public class LectorMensajes extends Thread {
    private Socket socket;

    public LectorMensajes(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String mensaje;

            // Hilo Secundario: Bloqueado en in.readLine()
            while ((mensaje = in.readLine()) != null) {
                // Imprime los mensajes entrantes sin interrumpir la escritura
                System.out.println(mensaje);
            }
        } catch (IOException e) {
            System.out.println("Conexión con el servidor finalizada.");
            System.exit(0);
        }
    }
}