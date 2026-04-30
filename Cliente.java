import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {
    public static void main(String[] args) {
        try {
            // Se conecta al puerto 5000
            Socket socket = new Socket("localhost", 5000);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in);

            // LectorMensajes inicia escucha
            new LectorMensajes(socket).start();

            // Hilo Principal: Captura el texto del teclado
            while (true) {
                String mensaje = scanner.nextLine();
                out.println(mensaje); // Lo envía directamente
            }
        } catch (IOException e) {
            System.out.println("Error al conectar con el servidor.");
        }
    }
}