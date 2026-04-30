import java.util.Scanner;

public class ControladorServidor extends Thread {
    private ChatManager manager;

    public ControladorServidor(ChatManager manager) {
        this.manager = manager;
    }

    @Override
    public void run() {
        Scanner scanner = new Scanner(System.in);
        // Buscando comando: fin
        while (true) {
            String comando = scanner.nextLine();
            if (comando.equalsIgnoreCase("fin")) { // Gatillo
                System.out.println("Iniciando secuencia de apagado...");
                manager.finalizarConexion(); // Calcula estadísticas y despide
                Servidor.detener(); // Se invoca Servidor.detener()
                System.exit(0); // Apagado total de la Máquina Virtual de Java
            }
        }
    }
}