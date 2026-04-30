import java.io.*;
import java.net.Socket;

public class ClienteHandler extends Thread { // 
    private Socket socket;
    private ChatManager manager;
    private PrintWriter out;
    private BufferedReader in;
    private String nick;
    private int contadorMensajes; // Vital para buscar al Spammer final 

    public ClienteHandler(Socket socket, ChatManager manager) {
        this.socket = socket;
        this.manager = manager;
        this.contadorMensajes = 0;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println("Introduce tu Nickname:");

            // --- MODIFICACIÓN 1: Evitar Nicks duplicados ---
            while (true) {
                this.nick = in.readLine();
                if (this.nick == null) {
                    return; // Si el cliente cierra la ventana antes de escribir nada, cortamos
                }

                // Comprobamos con el Manager si existe
                if (manager.nickExiste(this.nick)) {
                    out.println("Ese Nick ya está en uso. Por favor, introduce otro distinto:");
                } else {
                    break; // Nick válido y único, salimos del bucle de validación
                }
            }

            manager.agregarCliente(this);

            String mensaje;
            // Lee infinitamente lo que su cliente envía por el Socket
            while ((mensaje = in.readLine()) != null) {
                contadorMensajes++;

                if (mensaje.startsWith("/privado ")) {
                    String[] partes = mensaje.split(" ", 3);
                    if (partes.length == 3) {
                        manager.enviarPrivado(partes[1], partes[2], this);
                    }
                } else {
                    manager.broadcast("[" + nick + "]: " + mensaje);
                }
            }
        } catch (IOException e) {
            System.out.println("El cliente [" + nick + "] se ha desconectado abruptamente.");
        } finally {
            // --- MODIFICACIÓN 2: Limpieza al desconectar (Bloque finally) ---
            if (this.nick != null) {
                manager.eliminarCliente(this); // Lo sacamos de la lista oficial
            }
            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close(); // Cerramos el socket de forma limpia
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void enviarMensaje(String mensaje) {
        if (out != null) {
            out.println(mensaje);
        }
    }

    public String getNick() { return nick; }
    public int getContadorMensajes() { return contadorMensajes; }
}