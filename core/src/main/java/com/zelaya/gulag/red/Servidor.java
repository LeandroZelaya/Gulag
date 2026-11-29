package com.zelaya.gulag.red;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;

public class Servidor {
    private final DatagramSocket socket;
    private final SocketAddress[] clientes = new SocketAddress[2];
    private final long[] ultimaActividad = new long[2];
    private final boolean[] idConfirmado = new boolean[2];
    private final boolean[] inicioConfirmado = new boolean[2];
    private final Thread hilo;
    private volatile String error;

    public Servidor(int puerto) throws SocketException {
        socket = new DatagramSocket(puerto);
        hilo = new Thread(new Runnable() {
            @Override
            public void run() {
                recibirMensajes();
            }
        }, "servidor-gulag");
    }

    public void iniciar() {
        hilo.start();
    }

    private void recibirMensajes() {
        byte[] datos = new byte[ProtocoloRed.TAMANO_PAQUETE];
        DatagramPacket paquete = new DatagramPacket(datos, datos.length);
        long proximaRevision = 0;
        try {
            socket.setSoTimeout(ProtocoloRed.ESPERA_RECEPCION_MS);
            while (!socket.isClosed()) {
                try {
                    String mensaje = ProtocoloRed.recibir(socket, paquete);
                    procesar(mensaje, paquete.getSocketAddress());
                } catch (SocketTimeoutException tiempoAgotado) {
                    // La espera breve permite revisar a los clientes aunque no lleguen mensajes.
                }
                long ahora = System.currentTimeMillis();
                if (ahora >= proximaRevision) {
                    revisarClientes(ahora);
                    proximaRevision = ahora + ProtocoloRed.INTERVALO_MS;
                }
            }
        } catch (IOException fallo) {
            if (!socket.isClosed()) error = "Error: se interrumpió el servidor UDP.";
        } finally {
            cerrar();
        }
    }

    private synchronized void procesar(String mensaje, SocketAddress origen) {
        if (socket.isClosed()) return;
        if (ProtocoloRed.BUSCAR_PARTIDA.equals(mensaje)) {
            // Anunciar la sala no reserva un lugar.
            enviar(origen, ProtocoloRed.PARTIDA_ENCONTRADA);
            return;
        }
        int lugar = buscarCliente(origen);
        if (ProtocoloRed.CONEXION.equals(mensaje)) {
            if (lugar == -1) lugar = registrar(origen);
            if (lugar != -1) {
                ultimaActividad[lugar] = System.currentTimeMillis();
                enviar(origen, ProtocoloRed.IDENTIFICADOR + ";" + (lugar + 1));
            }
        } else if (lugar != -1) {
            switch (mensaje) {
                case ProtocoloRed.PONG:
                    // El cliente solo responde al PING después de recibir su ID.
                    idConfirmado[lugar] = true;
                    ultimaActividad[lugar] = System.currentTimeMillis();
                    break;
                case ProtocoloRed.CONFIRMACION_INICIO:
                    if (idConfirmado[0] && idConfirmado[1]) {
                        inicioConfirmado[lugar] = true;
                    }
                    ultimaActividad[lugar] = System.currentTimeMillis();
                    break;
                case ProtocoloRed.DESCONEXION:
                    quitarCliente(lugar);
                    break;
            }
        }
    }

    private int buscarCliente(SocketAddress origen) {
        for (int i = 0; i < clientes.length; i++) {
            if (origen.equals(clientes[i])) return i;
        }
        return -1;
    }

    private int registrar(SocketAddress origen) {
        for (int i = 0; i < clientes.length; i++) {
            if (clientes[i] == null) {
                clientes[i] = origen;
                return i;
            }
        }
        enviar(origen, ProtocoloRed.SERVIDOR_LLENO);
        return -1;
    }

    private synchronized void revisarClientes(long ahora) {
        if (socket.isClosed()) return;
        for (int i = 0; i < clientes.length; i++) {
            if (clientes[i] != null && ahora - ultimaActividad[i] >= ProtocoloRed.TIEMPO_LIMITE_MS) {
                quitarCliente(i);
            }
        }
        int cantidad = 0;
        for (boolean confirmado : idConfirmado) {
            if (confirmado) cantidad++;
        }
        for (int i = 0; i < clientes.length; i++) {
            if (clientes[i] != null) {
                enviar(clientes[i], ProtocoloRed.PING);
                if (idConfirmado[i]) enviar(clientes[i], ProtocoloRed.JUGADORES + ";" + cantidad);
                // Cada jugador confirma el inicio por separado.
                if (cantidad == clientes.length && !inicioConfirmado[i]) {
                    enviar(clientes[i], ProtocoloRed.INICIO);
                }
            }
        }
    }

    private void quitarCliente(int lugar) {
        clientes[lugar] = null;
        idConfirmado[lugar] = false;
        inicioConfirmado[0] = false;
        inicioConfirmado[1] = false;
    }

    private void enviar(SocketAddress destino, String mensaje) {
        try {
            ProtocoloRed.enviar(socket, destino, mensaje);
        } catch (IOException fallo) {
            // El siguiente envío periódico o el tiempo de espera resuelven el fallo.
        }
    }

    public String getError() {
        return error;
    }

    public synchronized void cerrar() {
        if (socket.isClosed()) return;
        for (int i = 0; i < clientes.length; i++) {
            if (clientes[i] != null) {
                enviar(clientes[i], ProtocoloRed.DESCONEXION);
                clientes[i] = null;
            }
        }
        socket.close();
    }
}
