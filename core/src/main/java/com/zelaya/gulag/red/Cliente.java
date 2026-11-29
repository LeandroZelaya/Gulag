package com.zelaya.gulag.red;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.PortUnreachableException;
import java.net.SocketAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;

public class Cliente {
    private final String direccion;
    private final int puerto;
    private final DatagramSocket socket;
    private final Thread hilo;
    private volatile int identificador;
    private volatile int cantidadJugadores;
    private volatile boolean inicioRecibido;
    private volatile boolean partidaEncontrada;
    private volatile boolean huboDosJugadores;
    private volatile String estadoFinal;

    public Cliente(int puerto) throws SocketException {
        this(null, puerto);
    }

    public Cliente(String direccion, int puerto) throws SocketException {
        this.direccion = direccion;
        this.puerto = puerto;
        socket = new DatagramSocket();
        hilo = new Thread(new Runnable() {
            @Override
            public void run() {
                recibirMensajes();
            }
        }, "cliente-gulag");
    }

    public void conectar() {
        hilo.start();
    }

    private void recibirMensajes() {
        byte[] datos = new byte[ProtocoloRed.TAMANO_PAQUETE];
        DatagramPacket paquete = new DatagramPacket(datos, datos.length);
        long proximoIntento = 0;
        long ultimaRespuesta = 0;
        try {
            socket.setSoTimeout(ProtocoloRed.ESPERA_RECEPCION_MS);
            SocketAddress servidor = direccion == null ? buscarServidor(paquete)
                : new InetSocketAddress(convertirIp(), puerto);
            if (servidor == null) {
                if (!socket.isClosed()) estadoFinal = "No se encontraron partidas.";
                return;
            }
            partidaEncontrada = direccion == null;
            // En UDP esto fija el origen que acepta el socket después de la búsqueda.
            socket.connect(servidor);
            long limiteConexion = System.currentTimeMillis() + ProtocoloRed.TIEMPO_LIMITE_MS;

            while (!socket.isClosed()) {
                long ahora = System.currentTimeMillis();
                if (identificador == 0 && ahora >= limiteConexion) {
                    estadoFinal = "Conexión perdida.";
                    return;
                }
                if (identificador != 0 && ahora - ultimaRespuesta >= ProtocoloRed.TIEMPO_LIMITE_MS) {
                    estadoFinal = "Conexión perdida.";
                    return;
                }
                try {
                    if (identificador == 0 && ahora >= proximoIntento) {
                        proximoIntento = ahora + ProtocoloRed.INTERVALO_MS;
                        enviar(ProtocoloRed.CONEXION);
                    }
                    String mensaje = ProtocoloRed.recibir(socket, paquete);
                    if (ProtocoloRed.SERVIDOR_LLENO.equals(mensaje) && identificador == 0) {
                        estadoFinal = "Servidor lleno.";
                        return;
                    }
                    if (ProtocoloRed.DESCONEXION.equals(mensaje)) {
                        estadoFinal = "Conexión perdida.";
                        return;
                    }
                    if (procesar(mensaje)) ultimaRespuesta = System.currentTimeMillis();
                } catch (SocketTimeoutException | PortUnreachableException sinRespuesta) {
                    // El siguiente intento o la revisión de actividad se hacen en el mismo hilo.
                }
            }
        } catch (IllegalArgumentException fallo) {
            estadoFinal = "Error: ingresá una dirección IPv4 válida.";
        } catch (IOException fallo) {
            if (!socket.isClosed()) estadoFinal = "Conexión perdida.";
        } finally {
            socket.close();
        }
    }

    private SocketAddress buscarServidor(DatagramPacket paquete) throws IOException {
        socket.setBroadcast(true);
        InetSocketAddress broadcast = new InetSocketAddress("255.255.255.255", puerto);
        InetSocketAddress local = new InetSocketAddress("127.0.0.1", puerto);
        long limite = System.currentTimeMillis() + ProtocoloRed.TIEMPO_LIMITE_MS;
        long proximoIntento = 0;
        while (!socket.isClosed() && System.currentTimeMillis() < limite) {
            long ahora = System.currentTimeMillis();
            if (ahora >= proximoIntento) {
                try {
                    ProtocoloRed.enviar(socket, broadcast, ProtocoloRed.BUSCAR_PARTIDA);
                } catch (IOException fallo) {
                    // El broadcast puede no estar disponible. Se conserva la prueba local.
                }
                ProtocoloRed.enviar(socket, local, ProtocoloRed.BUSCAR_PARTIDA);
                proximoIntento = ahora + ProtocoloRed.INTERVALO_MS;
            }
            try {
                String mensaje = ProtocoloRed.recibir(socket, paquete);
                if (ProtocoloRed.PARTIDA_ENCONTRADA.equals(mensaje) && paquete.getPort() == puerto) {
                    return paquete.getSocketAddress();
                }
            } catch (SocketTimeoutException | PortUnreachableException sinRespuesta) {
                // Reintentar la búsqueda hasta alcanzar el límite.
            }
        }
        return null;
    }

    private boolean procesar(String mensaje) throws IOException {
        String prefijo = ProtocoloRed.IDENTIFICADOR + ";";
        if (mensaje.equals(prefijo + "1") || mensaje.equals(prefijo + "2")) {
            if (identificador == 0) {
                cantidadJugadores = 1;
                identificador = Integer.parseInt(mensaje.substring(prefijo.length()));
            }
            return true;
        }
        if (identificador == 0) return false;
        if (ProtocoloRed.PING.equals(mensaje)) {
            enviar(ProtocoloRed.PONG);
            return true;
        }
        if (ProtocoloRed.INICIO.equals(mensaje)) {
            inicioRecibido = true;
            // También confirmar los reenvíos por si se perdió la respuesta anterior.
            enviar(ProtocoloRed.CONFIRMACION_INICIO);
            return true;
        }
        String jugadores = ProtocoloRed.JUGADORES + ";";
        if (mensaje.equals(jugadores + "1") || mensaje.equals(jugadores + "2")) {
            cantidadJugadores = Integer.parseInt(mensaje.substring(jugadores.length()));
            if (cantidadJugadores == 2) huboDosJugadores = true;
            return true;
        }
        return false;
    }

    private InetAddress convertirIp() throws IOException {
        String[] partes = direccion.split("[.]", -1);
        if (partes.length != 4) throw new IllegalArgumentException();
        byte[] ip = new byte[4];
        for (int i = 0; i < partes.length; i++) {
            int valor = Integer.parseInt(partes[i]);
            if (valor < 0 || valor > 255) throw new IllegalArgumentException();
            ip[i] = (byte) valor;
        }
        return InetAddress.getByAddress(ip);
    }

    private synchronized void enviar(String mensaje) throws IOException {
        ProtocoloRed.enviar(socket, socket.getRemoteSocketAddress(), mensaje);
    }

    public int getIdentificador() {
        return identificador;
    }

    public int getCantidadJugadores() {
        return estadoFinal == null ? cantidadJugadores : 0;
    }

    public boolean isCerrado() {
        return socket.isClosed();
    }

    public boolean isPartidaEncontrada() {
        return partidaEncontrada;
    }

    public String getEstado() {
        String finalizacion = estadoFinal;
        if (finalizacion != null) return finalizacion;
        if (identificador == 0) {
            return direccion == null && !partidaEncontrada ? "Buscando partida..." : "Conectando...";
        }
        if (inicioRecibido && cantidadJugadores == 2) return "La partida está lista.";
        if (huboDosJugadores && cantidadJugadores == 1) return "El otro jugador se desconectó. Esperando...";
        return "Esperando al segundo jugador...";
    }

    public synchronized void cerrar() {
        if (socket.isClosed()) return;
        estadoFinal = "Conexión cancelada.";
        try {
            if (socket.isConnected()) enviar(ProtocoloRed.DESCONEXION);
        } catch (IOException error) {
            // Si se pierde el aviso, el servidor libera el lugar por falta de respuesta.
        } finally {
            socket.close();
        }
    }
}
