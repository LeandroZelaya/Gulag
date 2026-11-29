package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.Main;
import com.zelaya.gulag.elementos.Imagen;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

public class PantallaResultadoRonda extends ScreenAdapter {
    private final Main main;
    private final int ganador;
    private final int ronda;
    private final int victoriasJugador1;
    private final int victoriasJugador2;
    private final FitViewport viewport = new FitViewport(Config.ANCHO, Config.ALTO, new OrthographicCamera());
    private Imagen fondo;
    private BitmapFont fuenteMarcador;
    private Texto[] textos;

    public PantallaResultadoRonda(Main main, int ganador, int ronda, int victoriasJugador1, int victoriasJugador2) {
        this.main = main;
        this.ganador = ganador;
        this.ronda = ronda;
        this.victoriasJugador1 = victoriasJugador1;
        this.victoriasJugador2 = victoriasJugador2;
    }

    @Override
    public void show() {
        int centro = Config.ANCHO / 2;
        fondo = new Imagen(Recursos.FONDOMENU);
        fondo.setSize(Config.ANCHO, Config.ALTO);
        fondo.setTransparencia(0.15f);

        fuenteMarcador = new BitmapFont();
        fuenteMarcador.getData().setScale(3f);
        textos = new Texto[] {
            Texto.centrado(Recursos.FUENTEMENU, "RONDA " + ronda, 25, Color.LIGHT_GRAY, centro, 545),
            Texto.centrado(Recursos.FUENTEMENU, "GANÓ JUGADOR " + ganador, 64, Color.valueOf("C57465"), centro, 460),
            Texto.centrado(fuenteMarcador, victoriasJugador1 + " : " + victoriasJugador2, centro, 330),
            Texto.centrado(Recursos.FUENTEMENU, "Presioná ENTER para continuar", 28, Color.WHITE, centro, 178)
        };
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            main.cambiarPantalla(new PantallaJuego(main, ronda + 1, victoriasJugador1, victoriasJugador2));
            return;
        }

        Render.limpiarPantalla(0.055f, 0.06f, 0.065f);
        Render.batch.setProjectionMatrix(viewport.getCamera().combined);
        Render.batch.begin();
        fondo.dibujar();
        for (Texto texto : textos) texto.dibujar();
        Render.batch.end();
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
    }

    @Override
    public void dispose() {
        if (textos == null) return;
        for (Texto texto : textos) texto.dispose();
        fuenteMarcador.dispose();
        fondo.dispose();
    }
}
