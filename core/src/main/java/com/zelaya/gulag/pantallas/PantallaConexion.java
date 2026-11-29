package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.Main;
import com.zelaya.gulag.elementos.Imagen;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.red.Cliente;
import com.zelaya.gulag.red.ProtocoloRed;
import com.zelaya.gulag.red.Servidor;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

import java.net.SocketException;

public class PantallaConexion extends ScreenAdapter {
    private final Main main;
    private final boolean anfitrion;
    private final FitViewport viewport = new FitViewport(Config.ANCHO, Config.ALTO, new OrthographicCamera());
    private final Vector3 raton = new Vector3();

    private Servidor servidor;
    private Cliente cliente;
    private String error;
    private Imagen fondo;
    private BitmapFont fuente;
    private Texto titulo;
    private Texto partidaEncontrada;
    private Texto estado;
    private Texto jugadores;
    private Texto opcionReintentar;
    private Texto opcionCancelar;

    public PantallaConexion(Main main, boolean anfitrion) {
        this.main = main;
        this.anfitrion = anfitrion;
    }

    @Override
    public void show() {
        fondo = new Imagen(Recursos.FONDOMENU);
        fondo.setSize(Config.ANCHO, Config.ALTO);
        fondo.setTransparencia(0.18f);
        fuente = new BitmapFont();
        fuente.getData().setScale(2f);
        int centro = Config.ANCHO / 2;
        String encabezado = anfitrion ? "CREAR PARTIDA" : "UNIRSE A PARTIDA";
        titulo = Texto.centrado(Recursos.FUENTEMENU, encabezado, 54, Color.RED, centro, 568);
        partidaEncontrada = Texto.centrado(fuente, "Partida encontrada.", centro, 440);
        estado = new Texto(fuente);
        jugadores = new Texto(fuente);
        opcionReintentar = Texto.centrado(fuente, "Reintentar (Enter)", centro, 190);
        opcionCancelar = Texto.centrado(fuente, "Cancelar (Esc)", centro, 115);

        if (anfitrion) crearSala();
        else conectar();
    }

    private void crearSala() {
        try {
            servidor = new Servidor(ProtocoloRed.PUERTO_PREDETERMINADO);
            servidor.iniciar();
            conectar();
        } catch (SocketException fallo) {
            error = "Error: no se pudo abrir el puerto UDP " + ProtocoloRed.PUERTO_PREDETERMINADO + ".";
        }
    }

    private void conectar() {
        error = null;
        try {
            int puerto = ProtocoloRed.PUERTO_PREDETERMINADO;
            cliente = anfitrion ? new Cliente("127.0.0.1", puerto) : new Cliente(puerto);
            cliente.conectar();
        } catch (SocketException fallo) {
            error = "Error: no se pudo abrir la conexión UDP.";
            if (servidor != null) servidor.cerrar();
        }
    }

    private boolean puedeReintentar() {
        return !anfitrion && (cliente == null || cliente.isCerrado());
    }

    @Override
    public void render(float delta) {
        viewport.unproject(raton.set(Gdx.input.getX(), Gdx.input.getY(), 0f));
        boolean clic = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || (seleccionada(opcionCancelar) && clic)) {
            main.getAudio().reproducirClic();
            main.volver();
            return;
        }
        if (puedeReintentar() && (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || (seleccionada(opcionReintentar) && clic))) {
            main.getAudio().reproducirClic();
            conectar();
        }
        actualizarTextos();

        Render.limpiarPantalla(0.07f, 0.08f, 0.09f);
        Render.batch.setProjectionMatrix(viewport.getCamera().combined);
        Render.batch.begin();
        fondo.dibujar();
        titulo.dibujar();
        if (cliente != null && cliente.isPartidaEncontrada() && !cliente.isCerrado()) {
            partidaEncontrada.dibujar();
        }
        estado.dibujar();
        jugadores.dibujar();
        if (puedeReintentar()) opcionReintentar.dibujar();
        opcionCancelar.dibujar();
        Render.batch.end();
    }

    private void actualizarTextos() {
        String mensaje = error;
        if (mensaje == null && servidor != null) mensaje = servidor.getError();
        if (mensaje == null) mensaje = cliente == null ? "Buscando partida..." : cliente.getEstado();
        centrar(estado, mensaje, 360);
        if (mensaje.startsWith("Error") || mensaje.equals("No se encontraron partidas.")
            || mensaje.equals("Servidor lleno.") || mensaje.equals("Conexión perdida.")
            || mensaje.startsWith("El otro jugador")) {
            estado.setColor(Color.SALMON);
        } else if (mensaje.equals("La partida está lista.")) {
            estado.setColor(Color.LIME);
        } else {
            estado.setColor(Color.WHITE);
        }

        int cantidad = cliente == null ? 0 : cliente.getCantidadJugadores();
        int identificador = cliente == null ? 0 : cliente.getIdentificador();
        String id = identificador == 0 ? "—" : Integer.toString(identificador);
        centrar(jugadores, "Jugadores: " + cantidad + " / 2     |     Tu ID: " + id, 290);
    }

    private void centrar(Texto texto, String contenido, int y) {
        texto.setTexto(contenido);
        texto.setPosition((int) ((Config.ANCHO - texto.getAncho()) / 2f), y);
    }

    private boolean seleccionada(Texto texto) {
        boolean encima = texto.contiene(raton.x, raton.y);
        texto.setColor(encima ? Color.YELLOW : Color.WHITE);
        return encima;
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
    }

    @Override
    public void dispose() {
        if (cliente != null) cliente.cerrar();
        if (servidor != null) servidor.cerrar();
        if (fondo != null) {
            fondo.dispose();
            titulo.dispose();
            fuente.dispose();
        }
    }
}
