package com.zelaya.gulag.elementos;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;

public class Mapa {
    private TiledMap mapa;
    private OrthogonalTiledMapRenderer renderizador;
    private final Obstaculos obstaculos;

    public Mapa(String ruta) {
        mapa = new TmxMapLoader().load(ruta);
        renderizador = new OrthogonalTiledMapRenderer(mapa);

        MapProperties propiedades = mapa.getProperties();
        int anchoMapa = propiedades.get("width", Integer.class)
            * propiedades.get("tilewidth", Integer.class);
        int altoMapa = propiedades.get("height", Integer.class)
            * propiedades.get("tileheight", Integer.class);
        obstaculos = new Obstaculos(anchoMapa, altoMapa);
        cargarObstaculos();
    }

    private void cargarObstaculos() {
        TiledMapTileLayer colisiones = (TiledMapTileLayer) mapa.getLayers().get("colisiones");
        if (colisiones == null) {
            System.out.println("Advertencia: no se encontró la capa 'colisiones' en el mapa");
            return;
        }

        colisiones.setVisible(false);
        int anchoTile = colisiones.getTileWidth();
        int altoTile = colisiones.getTileHeight();

        for (int fila = 0; fila < colisiones.getHeight(); fila++) {
            for (int columna = 0; columna < colisiones.getWidth(); columna++) {
                if (colisiones.getCell(columna, fila) != null) {
                    obstaculos.agregar(new Rectangle(
                        columna * anchoTile, fila * altoTile, anchoTile, altoTile
                    ));
                }
            }
        }
    }

    public void dibujar(OrthographicCamera camara) {
        renderizador.setView(camara);
        renderizador.render();
    }

    public Obstaculos getObstaculos() {
        return obstaculos;
    }

    public void dispose() {
        // Importante liberar también el renderizador
        if (renderizador != null) {
            renderizador.dispose();
        }
        if (mapa != null) {
            mapa.dispose();
        }
    }
}
