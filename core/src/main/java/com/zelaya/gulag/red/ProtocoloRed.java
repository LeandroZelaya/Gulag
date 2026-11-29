package com.zelaya.gulag.red;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;

public final class ProtocoloRed {
    public static final int PUERTO_PREDETERMINADO = 5000;
    public static final String BUSCAR_PARTIDA = "BUSCAR_PARTIDA";
    public static final String PARTIDA_ENCONTRADA = "PARTIDA_ENCONTRADA";
    public static final String CONEXION = "CONEXION";
    public static final String IDENTIFICADOR = "ID";
    public static final String JUGADORES = "JUGADORES";
    public static final String INICIO = "INICIO";
    public static final String CONFIRMACION_INICIO = "CONFIRMACION_INICIO";
    public static final String SERVIDOR_LLENO = "SERVIDOR_LLENO";
    public static final String DESCONEXION = "DESCONEXION";
    public static final String PING = "PING";
    public static final String PONG = "PONG";
    static final int INTERVALO_MS = 1000;
    static final int TIEMPO_LIMITE_MS = 5000;
    static final int ESPERA_RECEPCION_MS = 200;
    static final int TAMANO_PAQUETE = 64;

    private ProtocoloRed() {
    }

    static void enviar(DatagramSocket socket, SocketAddress destino, String mensaje) throws IOException {
        byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(datos, datos.length, destino));
    }

    static String recibir(DatagramSocket socket, DatagramPacket paquete) throws IOException {
        // El paquete reutilizado conserva la longitud del datagrama anterior.
        paquete.setLength(paquete.getData().length);
        socket.receive(paquete);
        return new String(paquete.getData(), paquete.getOffset(), paquete.getLength(), StandardCharsets.UTF_8);
    }
}
