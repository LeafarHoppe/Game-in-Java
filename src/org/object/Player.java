package org.object;

import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.graphics.Animation;
import org.graphics.Renderer;
import org.input.Input;
import org.world.World;

public class Player extends Mob{
    
    private float velocityY = 0;
    private float gravity = 400.0f;
    private float jumpHeight = 50;
    private int dir = 0;
    private int playerDir;
    
    public Player(float posX, float posY) {
        super(posX, posY);
        
        runSpeed = 100;
        width = 16;
        height = 16;
        playerDir = 0;
        Animation anim = new Animation();
        Animation anim2 = new Animation();
            try {
            anim.images.add(Renderer.loadImage("/resources/images/sprite.png"));
            } catch (IOException ex) {
                Logger.getLogger(Player.class.getName()).log(Level.SEVERE, null, ex);
            }

        animations = new Animation[]{
            anim
        };
    }
    
    public void update(float deltaTime){
        float moveX = 0;
        float moveY = 0;
        
        if(Input.getKey(KeyEvent.VK_LEFT)){
            moveX -= runSpeed;
            playerDir = 0;
            dir = 0;
        }
        if(Input.getKey(KeyEvent.VK_RIGHT)){
            moveX += runSpeed;
            playerDir = 1;
            dir = 1;
        }
        
        velocityY += gravity * deltaTime;
        if(doesCollide(posX, posY + 1)){
            if(Input.getKeyDown(KeyEvent.VK_UP)){
                velocityY = (float)-Math.sqrt(2 * jumpHeight * gravity);
            }
        }
        
        //DO Collisions
        if(doesCollide(posX + moveX * deltaTime, posY )){
            moveX -= moveX;
        }
        
        if(doesCollide(posX, posY + velocityY * deltaTime)){
            velocityY -= velocityY;
        }
        //END COLLISIONS
        if(Input.getKeyDown(KeyEvent.VK_S)){
            Bullet bullet = new Bullet(posX, posY, dir);
            World.currentWorld.addSprite(bullet);
                    
        }
        posX += moveX * deltaTime;
        posY += velocityY * deltaTime;
        
        Renderer.camX = posX;
        Renderer.camY = 100;
        
    }
    
    
}
