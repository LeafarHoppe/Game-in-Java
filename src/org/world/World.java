package org.world;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import org.object.Sprite;
import org.graphics.Assets;
import org.graphics.Renderer;

public class World {
    public static World currentWorld; // Referência global para o mundo atual
    
    public static final int TILE_SIZE = 18;
    public static ArrayList<Sprite> sprites = new ArrayList<>();
    
    // 0 = Ar, 1 = Bloco Sólido
    public static int[][] map = {
    {2, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 2},
    {3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4},
    {3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4},
    {3, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4},
    {3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0, 0, 4},
    {3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4},
    {3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 4},
    {3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 4},
    {3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4},
    {3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2},
    {3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 4},
    {3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0, 4},
    {3, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4},
    {3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4},
    {2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2}
};

    public static void addSprite(Sprite sprite) {
        sprites.add(sprite);
    }

    public static void update(float deltaTime) {
        for (int i = sprites.size() - 1; i >= 0; i--) {
            sprites.get(i).update(deltaTime);        
        }
    }

    public static void render(Graphics g) {
        float parallaxFactor = 0.2f;
        int bgTileSize = TILE_SIZE; // Você pode aumentar isso se quiser tiles de céu maiores

        // Desenha o céu em toda a extensão da tela
        // Usamos loops que cobrem a área visível, mas compensando o movimento da câmera
        for (int x = -bgTileSize; x < Renderer.gameWidth + bgTileSize; x += bgTileSize) {
            for (int y = -bgTileSize; y < Renderer.gameHeight + bgTileSize; y += bgTileSize) {
                
                // O segredo do Parallax: multiplicamos a posição da câmera pelo fator
                int drawX = (int) (x - (Renderer.camX * parallaxFactor) % bgTileSize);
                int drawY = (int) (y - (Renderer.camY * parallaxFactor) % bgTileSize);
                
                BufferedImage skyImg = Assets.getSprite("entities_21");
                if (skyImg != null) {
                    g.drawImage(skyImg, drawX, drawY, bgTileSize, bgTileSize, null);
                }
            }
        }
        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length; col++) {
                int tileType = map[row][col];
                
                if (tileType > 0) {
                    int x = (int) (col * TILE_SIZE - Renderer.camX);
                    int y = (int) (row * TILE_SIZE - Renderer.camY);
                    
                    BufferedImage tileImg = null;

                    // Escolhe a textura baseada no número na matriz
                    switch (tileType) {
                        
                        case 1:
                            tileImg = Assets.getSprite("entities_16"); // Grama
                            break;
                        case 2:
                            tileImg = Assets.getSprite("entities_17"); // Terra
                            break;
                        case 3:
                            tileImg = Assets.getSprite("entities_18"); // Terra esquerda
                            break; 
                        case 4:
                            tileImg = Assets.getSprite("entities_19"); // Terra direita
                            break; 
                        case 5:
                            tileImg = Assets.getSprite("entities_20"); // Terra superior
                            break; 
                    }

                    if (tileImg != null) {
                        g.drawImage(tileImg, x, y, TILE_SIZE, TILE_SIZE, null);
                    }
                }
            }
        }

        // Renderiza os Sprites (Player, etc.)
        for (int i = 0; i < sprites.size(); i++) {
            sprites.get(i).render(g);
        }
    }

    // Função de checagem de colisão na matriz
    public static boolean isSolid(float x, float y) {
        int col = (int) (x / TILE_SIZE);
        int row = (int) (y / TILE_SIZE);

        // Verifica se está fora dos limites do mapa
        if (row < 0 || row >= map.length || col < 0 || col >= map[0].length) {
            return false;
        }

        // Se o valor for diferente de 0, é sólido (Grama, Terra, etc.)
        return map[row][col] > 0;
    }

    // Dentro de World.java, adicione um reset se necessário
    public static void init() {
        sprites.clear();
    }
}