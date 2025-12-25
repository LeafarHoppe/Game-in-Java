package org.game;

import org.graphics.Assets;
import org.graphics.Renderer;
import org.object.BadGuy;
import org.object.Player;
import org.world.World;

public class Game {
    public static void main(String[] args) {
        Renderer.init();
        Assets.loadSpritesheet("entities", "/resources/images/spritesheet.png", 16, 16);
        World.currentWorld = new World();
        
        // Player em posição segura (Tile vazio)
        World.addSprite(new Player(32, 32)); 
        World.addSprite(new BadGuy(19, 32)); 
        
        // BadGuy em posição segura (dentro dos 320x128 pixels do mapa)
        // X=150 (coluna 9), Y=32 (linha 2)
        World.addSprite(new BadGuy(150, 32));
    }
    public static void quit(){
        System.exit(0);
   }
}
 