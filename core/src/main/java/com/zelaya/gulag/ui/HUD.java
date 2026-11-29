package com.zelaya.gulag.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Render;

public class HUD {
    private static final Color VERDE_MILITAR = Color.valueOf("788752");
    private static final Color ROJO_OSCURO = Color.valueOf("9A3D40");
    private static final Color FONDO = Color.valueOf("2A2D2F");
    private static final Color BORDE = Color.valueOf("62696C");
    private static final Color PANEL = Color.valueOf("171A1C");
    private static final int MARGEN = 44;
    private static final int ANCHO_BARRA = 400;
    private static final int X_BARRA_RIVAL = Config.ANCHO - MARGEN - ANCHO_BARRA;

    private final OrthographicCamera camara = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(Config.ANCHO, Config.ALTO, camara);
    private final ShapeRenderer formas = new ShapeRenderer();
    private final BitmapFont fuente = new BitmapFont();
    private final Texto nombreJugador1;
    private final Texto nombreJugador2;
    private final Texto numeroRonda;
    private final Texto marcador;
    private final int victoriasJugador1;
    private final int victoriasJugador2;

    public HUD(int ronda, int victoriasJugador1, int victoriasJugador2) {
        this.victoriasJugador1 = victoriasJugador1;
        this.victoriasJugador2 = victoriasJugador2;
        fuente.getData().setScale(1.5f);
        nombreJugador1 = new Texto(fuente);
        nombreJugador1.setTexto("JUGADOR 1");
        nombreJugador1.setPosition(MARGEN, 695);
        nombreJugador2 = new Texto(fuente);
        nombreJugador2.setTexto("JUGADOR 2");
        nombreJugador2.setPosition((int) (Config.ANCHO - MARGEN - nombreJugador2.getAncho()), 695);
        numeroRonda = Texto.centrado(fuente, "RONDA " + ronda, Config.ANCHO / 2, 695);
        marcador = Texto.centrado(fuente, victoriasJugador1 + " : " + victoriasJugador2, Config.ANCHO / 2, 664);
    }

    public void dibujar(int vidaJugador1, int vidaJugador2) {
        viewport.apply();
        formas.setProjectionMatrix(camara.combined);
        formas.begin(ShapeRenderer.ShapeType.Filled);
        formas.setColor(PANEL);
        formas.rect(MARGEN - 12, 628, ANCHO_BARRA + 24, 80);
        formas.rect(X_BARRA_RIVAL - 12, 628, ANCHO_BARRA + 24, 80);
        formas.rect(Config.ANCHO / 2f - 96, 628, 192, 80);
        dibujarBarra(MARGEN, vidaJugador1, VERDE_MILITAR, false);
        dibujarBarra(X_BARRA_RIVAL, vidaJugador2, ROJO_OSCURO, true);
        for (int i = 0; i < 3; i++) {
            dibujarVictoria(MARGEN + i * 28, i < victoriasJugador1, VERDE_MILITAR);
            dibujarVictoria(Config.ANCHO - MARGEN - 22 - i * 28, i < victoriasJugador2, ROJO_OSCURO);
        }
        formas.end();

        Render.batch.setProjectionMatrix(camara.combined);
        Render.batch.begin();
        nombreJugador1.dibujar();
        nombreJugador2.dibujar();
        numeroRonda.dibujar();
        marcador.dibujar();
        Render.batch.end();
    }

    private void dibujarBarra(float x, int vida, Color color, boolean desdeDerecha) {
        float anchoInterior = ANCHO_BARRA - 4;
        float relleno = anchoInterior * MathUtils.clamp(vida, 0, 100) / 100f;
        formas.setColor(BORDE);
        formas.rect(x, 652, ANCHO_BARRA, 18);
        formas.setColor(FONDO);
        formas.rect(x + 2, 654, anchoInterior, 14);
        formas.setColor(color);
        float inicio = desdeDerecha ? x + 2 + anchoInterior - relleno : x + 2;
        formas.rect(inicio, 654, relleno, 14);
    }

    private void dibujarVictoria(float x, boolean ganada, Color color) {
        formas.setColor(BORDE);
        formas.rect(x, 636, 22, 8);
        formas.setColor(ganada ? color : FONDO);
        formas.rect(x + 1, 637, 20, 6);
    }

    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
    }

    public void dispose() {
        formas.dispose();
        fuente.dispose();
    }
}
