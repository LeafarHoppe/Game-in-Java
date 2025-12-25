package org.object;

import org.graphics.Animation;
import org.graphics.Assets;
import org.world.World;

public class BadGuy extends Mob {
    
    private float velocityY = 0;
    private float gravity = 400.0f;
    private int direction = 1; // 1 = direita, -1 = esquerda

    public BadGuy(float posX, float posY) {
        super(posX, posY);
        this.runSpeed = 50.0f; // Certifique-se de que a velocidade não seja zero
        this.width = 16;
        this.height = 16;

        this.animations = new Animation[2]; // 0: Esquerda, 1: Direita
        
        // Direita (Frame 8)
        Animation animDir = new Animation();
        animDir.frames.add(Assets.getSprite("entities_9"));
        this.animations[1] = animDir;

        // Esquerda (Frame 9)
        Animation animEsq = new Animation();
        animEsq.frames.add(Assets.getSprite("entities_8"));
        this.animations[0] = animEsq;
    }
    
    @Override
    public void update(float deltaTime){
        // 1. Gravidade
        velocityY += gravity * deltaTime;
        
        // 2. Movimento Horizontal Lógico
        float moveX = direction * runSpeed;
        float nextX = posX + moveX * deltaTime;
        
        // 3. Colisão com o cenário (Matriz)
        if(!checkWallCollision(nextX, posY)) {
            posX = nextX;
        } else {
            direction = -direction; // Inverte direção ao bater na parede
        }
        
        // --- O SEGREDO ESTÁ AQUI ---
        // Se direction for 1, currentAnimation = 1.
        // Se direction for -1, currentAnimation = 0.
        currentAnimation = (direction + 1) / 2;
        // ---------------------------

        // 4. Colisão Vertical
        float nextY = posY + velocityY * deltaTime;
        if(!checkWallCollision(posX, nextY)) {
            posY = nextY;
        } else {
            velocityY = 0; 
        }

        // Chama o update da classe pai para processar o tempo da animação
        super.update(deltaTime);
    }

    private boolean checkWallCollision(float x, float y) {
        // Usando margens pequenas para evitar travamentos nos cantos
        float m = 1; 
        boolean topLeft     = World.isSolid(x + m, y + m);
        boolean topRight    = World.isSolid(x + width - m, y + m);
        boolean bottomLeft  = World.isSolid(x + m, y + height - m);
        boolean bottomRight = World.isSolid(x + width - m, y + height - m);
        return topLeft || topRight || bottomLeft || bottomRight;
    }
}