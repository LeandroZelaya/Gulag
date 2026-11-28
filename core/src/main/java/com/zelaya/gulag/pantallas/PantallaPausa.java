package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.Main;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

public class PantallaPausa extends ScreenAdapter {
    private final Main main;
    private final FitViewport viewport = new FitViewport(Config.ANCHO, Config.ALTO, new OrthographicCamera());
    private final Vector3 ratonPos = new Vector3();

    private Texto tituloPausa;
    private Texto opcionReanudar;
    private Texto opcionConfig;
    private Texto opcionMenu;

    public PantallaPausa(Main main) {
        this.main = main;
    }

    @Override
    public void show() {
        if (tituloPausa == null) {
            tituloPausa = Texto.centrado(Recursos.FUENTEMENU, "PAUSA", 80, Color.RED, Config.ANCHO / 2, 520);
            opcionReanudar = Texto.centrado(Recursos.FUENTEMENU, "Reanudar", 45, Color.WHITE, Config.ANCHO / 2, 350);
            opcionConfig = Texto.centrado(Recursos.FUENTEMENU, "Configuración", 45, Color.WHITE, Config.ANCHO / 2, 265);
            opcionMenu = Texto.centrado(Recursos.FUENTEMENU, "Salir al menú", 45, Color.WHITE, Config.ANCHO / 2, 180);
        }
    }

    @Override
    public void render(float delta) {
        Render.limpiarPantalla(0.1f, 0.1f, 0.15f);
        Render.batch.setProjectionMatrix(viewport.getCamera().combined);

        viewport.unproject(ratonPos.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        boolean clic = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
            || (seleccionada(opcionReanudar) && clic)) {
            main.volver();
            return;
        }
        if (seleccionada(opcionConfig) && clic) {
            main.getAudio().reproducirClic();
            main.abrirTemporal(new PantallaConfig(main));
            return;
        }
        if (seleccionada(opcionMenu) && clic) {
            main.cambiarPantalla(new PantallaMenu(main));
            return;
        }

        Render.batch.begin();
        tituloPausa.dibujar();
        opcionReanudar.dibujar();
        opcionConfig.dibujar();
        opcionMenu.dibujar();
        Render.batch.end();
    }

    private boolean seleccionada(Texto opcion) {
        boolean encima = opcion.contiene(ratonPos.x, ratonPos.y);
        opcion.setColor(encima ? Color.YELLOW : Color.WHITE);
        return encima;
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
    }

    @Override
    public void dispose() {
        if (tituloPausa == null) return;
        tituloPausa.dispose();
        opcionReanudar.dispose();
        opcionConfig.dispose();
        opcionMenu.dispose();
    }
}
