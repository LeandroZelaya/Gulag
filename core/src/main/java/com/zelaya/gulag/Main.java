package com.zelaya.gulag;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.zelaya.gulag.gestores.GestorAudio;
import com.zelaya.gulag.gestores.GestorConfiguracion;
import com.zelaya.gulag.pantallas.PantallaMenu;
import com.zelaya.gulag.utiles.Render;

import java.util.ArrayDeque;

public class Main extends Game {
    private final ArrayDeque<Screen> pantallasAnteriores = new ArrayDeque<>();
    private GestorConfiguracion configuracion;
    private GestorAudio audio;

    @Override
    public void create() {
        Render.batch = new SpriteBatch();
        configuracion = new GestorConfiguracion(Gdx.app.getPreferences("gulag-configuracion"));
        configuracion.aplicarPantallaGuardada();
        audio = new GestorAudio(configuracion);
        setScreen(new PantallaMenu(this));
    }

    public GestorConfiguracion getConfiguracion() { return configuracion; }
    public GestorAudio getAudio() { return audio; }

    /** Guarda la pantalla actual para recuperarla con el mismo estado. */
    public void abrirTemporal(Screen pantalla) {
        pantallasAnteriores.push(getScreen());
        setScreen(pantalla);
    }

    public void volver() {
        Screen cerrada = getScreen();
        setScreen(pantallasAnteriores.pop());
        cerrada.dispose();
    }

    public void cambiarPantalla(Screen pantalla) {
        liberarPantallas();
        setScreen(pantalla);
    }

    private void liberarPantallas() {
        Screen actual = getScreen();
        setScreen(null);
        if (actual != null) actual.dispose();
        while (!pantallasAnteriores.isEmpty()) pantallasAnteriores.pop().dispose();
    }

    @Override
    public void dispose() {
        liberarPantallas();
        if (audio != null) audio.dispose();
        if (Render.batch != null) Render.batch.dispose();
    }
}
