package org.object;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.graphics.Animation;
import org.graphics.Renderer;
import org.world.World;

public class Bullet extends Sprite {

    public int direction = 0; 
    public float speed = 400.0f;
    public float damage = 10.0f;
    public boolean dead = false; 
    
    // Timer para a bala sumir após 2 segundos (caso não bata em nada)
    private float lifeTime = 2.0f;

    public Bullet(float posX, float posY, int direction) {
        super(posX, posY);
        this.direction = direction;
        this.width = 8;
        this.height = 8;
        this.isSolid = false; 
        
        Animation anim = new Animation();
        try {
            anim.frames.add(Renderer.loadImage("/resources/images/bullet_0.png"));
        } catch (IOException ex) {
            Logger.getLogger(Bullet.class.getName()).log(Level.SEVERE, null, ex);
        }
        animations = new Animation[]{ anim };
    }
    
    @Override
    public void update(float deltaTime){
        // 1. Contador de vida
        lifeTime -= deltaTime;
        if(lifeTime <= 0) dead = true;

        // 2. Movimento
        float moveX = (direction == 0) ? -speed : speed;
        float nextX = posX + moveX * deltaTime;

        // 3. Colisão com a Matriz
        // Checamos o ponto central da bala para a colisão ser mais precisa
        if(World.isSolid(nextX + width/2, posY + height/2)) {
            dead = true; 
        } else {
            posX = nextX;
        }
        
        // 4. Checagem de colisão com inimigos
        checkInimigoCollision();
    }
    
    private void checkInimigoCollision() {
        for(int i = 0; i < World.sprites.size(); i++) {
            Sprite s = World.sprites.get(i);
            
            // Se o sprite for um BadGuy e a bala encostar nele
            if(s instanceof BadGuy) {
                if(this.posX < s.posX + s.width &&
                   this.posX + this.width > s.posX &&
                   this.posY < s.posY + s.height &&
                   this.posY + this.height > s.posY) {
                    
                    // Marcar bala como morta e você pode adicionar lógica de dano aqui
                    dead = true;
                    // Exemplo: ((BadGuy) s).takeDamage(damage);
                }
            }
        }
    }
    
    public boolean isDead() {
        return dead;
    }
}