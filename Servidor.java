import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {
    private static ServerSocket serverSocket;
    private static boolean ejecutable = true;

    public static void main(String[] args) {
        ChatManager manager = new ChatManager();

        System.out.println("ESTADO: EJECUTABLE = true");
        System.out.println("ESCUCHANDO_PUERTO: 5000");

        // Iniciamos el administrador en segundo plano
        new ControladorServidor(manager).start();

        try {
            serverSocket = new ServerSocket(5000); // Puerto 5000 abierto 

            while (ejecutable) {
                // Bloqueado en serverSocket.accept() 
                Socket socketCliente = serverSocket.accept();

                // Crea un nuevo ClienteHandler [cite: 255]
                ClienteHandler handler = new ClienteHandler(socketCliente, manager);
                handler.start();
            }
        } catch (IOException e) {
            // El cierre forzado del Socket interrumpe el bloqueo limpiamente
            System.out.println("Servidor cerrado.");
        }
    }

    public static void detener() {
        ejecutable = false; // Bandera ejecutable = false 
        try {
            if (serverSocket != null) {
                serverSocket.close(); // Rompe el bloqueo infinito
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}