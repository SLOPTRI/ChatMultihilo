# Chat Multihilo en Java (Sockets TCP)

## Descripción
Este proyecto es una aplicación de mensajería instantánea cliente-servidor desarrollada en Java. Simula el comportamiento básico de plataformas como WhatsApp o Telegram, permitiendo la comunicación en tiempo real entre múltiples usuarios de forma concurrente mediante el uso de Sockets TCP y programación multihilo.

## Funcionalidades Principales
* **Multicliente y Concurrencia:** El servidor puede gestionar múltiples clientes conectados simultáneamente gracias a la delegación de conexiones en hilos independientes (`ClienteHandler`).
* **Mensajería Global (Broadcast):** Los usuarios pueden enviar mensajes públicos que se difunden a todos los clientes conectados al chat.
* **Mensajes Privados:** Posibilidad de enviar mensajes directos a un usuario específico mediante el comando `/privado destinatario mensaje`.
* **Identificación Única:** Cada usuario debe registrarse con un Nickname único al entrar.
* **Cierre Seguro y Estadísticas:** El servidor puede apagarse de forma limpia con el comando `fin`, avisando a los clientes y calculando quién ha sido el usuario más activo (Spammer).

## Tecnologías Utilizadas
* **Lenguaje:** Java.
* **Red:** `java.net.Socket` y `java.net.ServerSocket` (Puerto 5000).
* **Concurrencia:** `Thread` y métodos `synchronized`.

## Instrucciones de Ejecución

1. **Iniciar el Servidor:**
    * Ejecuta la clase `Servidor.java`.
    * El servidor se quedará escuchando en el puerto 5000.
2. **Iniciar los Clientes:**
    * Ejecuta la clase `Cliente.java` en diferentes terminales.
    * Introduce un Nickname cuando el servidor te lo solicite.
3. **Comandos disponibles:**
    * En el cliente: Escribe `/privado [Nick] [Mensaje]` para enviar un mensaje privado.
    * En el servidor: Escribe `fin` en la consola para apagar el servidor de forma segura y ver las estadisticas.

## Diagrama de Secuencia (Envío de Mensajes)
El siguiente diagrama representa el flujo de comunicación desde que un cliente se conecta hasta que envía mensajes:
```mermaid
sequenceDiagram
    autonumber
    actor Cliente1 as Cliente (Ana)
    participant Handler1 as ClienteHandler (Ana)
    participant Manager as ChatManager
    participant Handler2 as ClienteHandler (Bob)
    actor Cliente2 as Cliente (Bob)

    Note over Cliente1, Manager: FASE 1: Conexión y Registro
    Cliente1->>Handler1: Conexión mediante Socket
    Handler1->>Cliente1: "Introduce tu Nickname:"
    Cliente1->>Handler1: Envía Nick: "Ana"
    Handler1->>Manager: agregarCliente(this)
    Manager-->>Handler1: Cliente añadido
    Manager->>Handler2: broadcast("[Ana] se ha conectado")
    Handler2->>Cliente2: Imprime: "[Ana] se ha conectado"

    Note over Cliente1, Cliente2: FASE 2: Mensaje Público (Broadcast)
    Cliente1->>Handler1: Envía texto: "Hola a todos"
    Handler1->>Manager: broadcast("[Ana]: Hola a todos")
    Manager->>Handler2: enviarMensaje("[Ana]: Hola a todos")
    Handler2->>Cliente2: Imprime: "[Ana]: Hola a todos"

    Note over Cliente1, Cliente2: FASE 3: Mensaje Privado
    Cliente1->>Handler1: Envía texto: "/privado Bob ¿Qué tal?"
    Handler1->>Manager: enviarPrivado("Bob", "¿Qué tal?", HandlerAna)
    Manager->>Handler2: enviarMensaje("[Privado de Ana]: ¿Qué tal?")
    Handler2->>Cliente2: Imprime: "[Privado de Ana]: ¿Qué tal?"