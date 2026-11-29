package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.zelaya.gulag.Main;
import com.zelaya.gulag.ui.HUD;
import com.zelaya.gulag.elementos.Mapa;
import com.zelaya.gulag.entidades.Cuchillo;
import com.zelaya.gulag.entidades.Jugador;
import com.zelaya.gulag.gestores.GestorEntradas;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

public class PantallaJuego implements Screen {
    private Main main;
    private OrthographicCamera camara;
    private Viewport viewport;
    private Mapa mapa;
    private Jugador jugador;
    private Jugador rival;
    private Cuchillo cuchillo;
    private GestorEntradas gestorEntradas;
    private HUD hud;

    private final Vector3 posicionRaton = new Vector3();
    private final int ronda;
    private int victoriasJugador1;
    private int victoriasJugador2;
    private int vidaJugador = 100;
    private int vidaRival = 100;
    private float tiempoDesdeUltimoAtaque = 0;

    private final float CENTRO_MAPA_X = 640f / 2f;
    private final float CENTRO_MAPA_Y = 368f / 2f;

    public PantallaJuego(Main main) {
        this(main, 1, 0, 0);
    }

    PantallaJuego(Main main, int ronda, int victoriasJugador1, int victoriasJugador2) {
        this.main = main;
        this.ronda = ronda;
        this.victoriasJugador1 = victoriasJugador1;
        this.victoriasJugador2 = victoriasJugador2;
        camara = new OrthographicCamera();
        camara.zoom = 0.62f;
        camara.position.set(CENTRO_MAPA_X, CENTRO_MAPA_Y + 28f, 0f);
        viewport = new FitViewport(Config.ANCHO, Config.ALTO, camara);
    }

    @Override
    public void show() {
        if (mapa == null) {
            mapa = new Mapa(Recursos.MAPA);
        }

        if (gestorEntradas == null) {
            gestorEntradas = new GestorEntradas();
        }
        Gdx.input.setInputProcessor(gestorEntradas);

        if (jugador == null) {
            jugador = new Jugador(
                mapa.getObstaculos(),
                16f,
                144f,
                Recursos.PIERNAS,
                Recursos.TORSO,
                Recursos.ATAQUE_PUNO
            );
        }

        if (rival == null) {
            rival = new Jugador(
                mapa.getObstaculos(),
                592f,
                144f,
                Recursos.PIERNAS_2,
                Recursos.TORSO_2,
                Recursos.ATAQUE_PUNO_2
            );
            rival.orientarHacia(0f, 160f);
        }

        if (hud == null) {
            hud = new HUD(ronda, victoriasJugador1, victoriasJugador2);
        }

        if (cuchillo == null) {
            cuchillo = new Cuchillo(80f, 144f);
        }

        main.getAudio().reproducirJuego();
    }

    @Override
    public void render(float delta) {
        Render.limpiarPantalla(0.1f, 0.1f, 0.1f);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            main.abrirTemporal(new PantallaPausa(main));
            return;
        }

        actualizarJugadorLocal(delta);
        if (gestorEntradas.consumirRecogida() && cuchillo.recoger(jugador.getHitbox())) {
            jugador.equiparCuchillo();
        }
        tiempoDesdeUltimoAtaque += delta;

        if (gestorEntradas.atacando && tiempoDesdeUltimoAtaque > 0.4f) {
            if (jugador.getBounds().overlaps(rival.getBounds())) {
                vidaRival -= 20;
                tiempoDesdeUltimoAtaque = 0;
            }
        }

        if (vidaJugador <= 0 || vidaRival <= 0) {
            mostrarResultado(vidaJugador <= 0 ? 2 : 1);
            return;
        }

        viewport.apply();

        posicionRaton.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        viewport.unproject(posicionRaton);
        jugador.orientarHacia(posicionRaton.x, posicionRaton.y);

        mapa.dibujar(camara);
        Render.batch.setProjectionMatrix(camara.combined);
        Render.batch.begin();
        cuchillo.dibujar();
        jugador.dibujar();
        rival.dibujar();
        Render.batch.end();

        hud.dibujar(vidaJugador, vidaRival);
    }

    private void mostrarResultado(int ganador) {
        if (ganador == 1) {
            victoriasJugador1++;
        } else {
            victoriasJugador2++;
        }

        if (victoriasJugador1 >= 3 || victoriasJugador2 >= 3) {
            main.cambiarPantalla(new PantallaFinPartida(main, ganador, ronda, victoriasJugador1, victoriasJugador2));
        } else {
            main.cambiarPantalla(new PantallaResultadoRonda(main, ganador, ronda, victoriasJugador1, victoriasJugador2));
        }
    }

    private void actualizarJugadorLocal(float delta) {
        float movimientoX = 0f;
        float movimientoY = 0f;
        if (gestorEntradas.isIzquierda()) movimientoX -= 1f;
        if (gestorEntradas.isDerecha()) movimientoX += 1f;
        if (gestorEntradas.isAbajo()) movimientoY -= 1f;
        if (gestorEntradas.isArriba()) movimientoY += 1f;

        jugador.actualizar(
            delta, movimientoX, movimientoY, Gdx.input.isButtonPressed(Input.Buttons.LEFT), rival.getHitbox()
        );
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, false);
        hud.resize(ancho, alto);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {
        main.getAudio().reproducirJuego();
    }

    @Override
    public void hide() {
        main.getAudio().pausarMusica();
        gestorEntradas.limpiar();
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (mapa != null) mapa.dispose();
        if (jugador != null) jugador.dispose();
        if (rival != null) rival.dispose();
        if (cuchillo != null) cuchillo.dispose();
        if (hud != null) hud.dispose();

    }
}
