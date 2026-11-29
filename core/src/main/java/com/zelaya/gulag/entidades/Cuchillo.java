package com.zelaya.gulag.entidades;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

public class Cuchillo {
    private final Texture textura;
    private final Rectangle hitbox;
    private boolean disponible = true;

    public Cuchillo(float x, float y) {
        textura = new Texture(Gdx.files.internal(Recursos.CUCHILLO));
        hitbox = new Rectangle(x, y, textura.getWidth(), textura.getHeight());
    }

    public boolean recoger(Rectangle hitboxJugador) {
        if (!disponible || !hitboxJugador.overlaps(hitbox)) {
            return false;
        }
        disponible = false;
        return true;
    }

    public void dibujar() {
        if (disponible) {
            Render.batch.draw(textura, hitbox.x, hitbox.y);
        }
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public void dispose() {
        textura.dispose();
    }
}
