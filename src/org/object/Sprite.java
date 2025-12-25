package org.object;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import org.graphics.Animation;
import org.graphics.Renderer;
import org.world.World;

public class Sprite {
    public float posX = 0;
    public float posY = 0;
    
    public Animation[] animations;
    public int currentAnimation = 0;
    
    public float width = 0;
    public float height = 0;
    
    public boolean isSolid = true;
    
    public Sprite(float posX, float posY){
        this.posX = posX;
        this.posY = posY;
    }
    
    public void update(float deltaTime){
        // Atualiza a animação atual se ela existir
        if (animations != null && currentAnimation < animations.length) {
            animations[currentAnimation].update(deltaTime);
        }
    }

    public void render(Graphics g){
        if(animations == null || currentAnimation >= animations.length){
            return;
        }
        
        // Apenas pegamos a imagem. O "update" do tempo agora fica no método update() acima.
        BufferedImage image = animations[currentAnimation].getImage();
        
        if(image == null) return;
        
        // CÁLCULO DA CÂMERA:
        int screenX = (int) (posX - Renderer.camX);
        int screenY = (int) (posY - Renderer.camY);
        
        g.drawImage(image, screenX, screenY, (int)width, (int)height, null);
    }
    
    protected boolean doesCollide(float x, float y){
        for(Sprite sprite : World.sprites){ 
            if(sprite == this || !sprite.isSolid) continue;
            
            if(x < sprite.posX + sprite.width &&
               x + width > sprite.posX &&
               y < sprite.posY + sprite.height &&
               y + height > sprite.posY){
                return true;
            }
        }
        return false;
    }
}