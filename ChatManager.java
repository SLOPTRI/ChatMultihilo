import java.util.ArrayList;

public class ChatManager {
    // Mantiene la lista oficial de clientes
    private ArrayList<ClienteHandler> clientes = new ArrayList<>();

    // El poder de synchronized impide que dos hilos colisionen 
    public synchronized void agregarCliente(ClienteHandler nuevoCliente) {
        clientes.add(nuevoCliente);
        broadcast("[" + nuevoCliente.getNick() + "] se ha conectado");
    }

    // Comprueba si el nick ya está en la lista de clientes
    public synchronized boolean nickExiste(String nickBuscado) {
        for (ClienteHandler cl : clientes) {
            if (cl.getNick().equalsIgnoreCase(nickBuscado)) {
                return true; // El nick ya existe
            }
        }
        return false; // El nick está libre
    }

    // Elimina al cliente de la lista y avisa al resto
    public synchronized void eliminarCliente(ClienteHandler clienteQueSeVa) {
        if (clientes.remove(clienteQueSeVa)) {
            broadcast("[" + clienteQueSeVa.getNick() + "] se ha desconectado del chat.");
        }
    }

    public synchronized void broadcast(String mensaje) {
        // 1 Bucle. Recorre todos los clientes y envía a todos
        for (ClienteHandler cl : clientes) {
            cl.enviarMensaje(mensaje);
        }
        System.out.println("SALIDA EN PANTALLAS: " + mensaje);
    }

    public synchronized void enviarPrivado(String destinatario, String mensaje, ClienteHandler remitente) {
        boolean existe = false;

        // Primer Bucle: Busca el Nick
        for (ClienteHandler cl : clientes) {
            if (cl.getNick().equals(destinatario)) {
                cl.enviarMensaje("[Privado de " + remitente.getNick() + "]: " + mensaje);
                remitente.enviarMensaje("[Privado para " + destinatario + "]: " + mensaje);
                existe = true;
                break; // Envía mensaje directo y termina
            }
        }

        // Si no existe -> Segundo Bucle (Fallback)
        if (!existe) {
            for (ClienteHandler cl : clientes) {
                // Busca al remitente y envía error
                if (cl == remitente) {
                    cl.enviarMensaje("El usuario [" + destinatario + "] no existe.");
                }
            }
        }
    }

    public synchronized void finalizarConexion() {
        if (clientes.isEmpty()) return;

        // Diagnóstico Final: Cazando al Spammer
        ClienteHandler spammer = clientes.get(0);

        // Itera comparando con el resto
        for (ClienteHandler cl : clientes) {
            if (cl.getContadorMensajes() > spammer.getContadorMensajes()) {
                spammer = cl;
            }
            cl.enviarMensaje("El servidor se va a apagar. Desconectando...");
        }

        System.out.println("El usuario que más mensajes ha enviado es: " +
                spammer.getNick() + " con " +
                spammer.getContadorMensajes() + " mensajes.");
    }
}