package org.object;

import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import org.graphics.Animation;
import org.graphics.Assets;
import org.graphics.Renderer;
import org.input.Input;
import org.world.World;

public class Player extends Mob {
    
    private float velocityY = 0;
    private float gravity = 800.0f; 
    private float jumpHeight = 40;
    private int dir = 1; // 0 = Esquerda, 1 = Direita
    
    public Player(float posX, float posY) {
        super(posX, posY);
        this.width = 16;
        this.height = 16;
        
        this.animations = new Animation[2]; // 0: Esquerda, 1: Direita

        // Animação Direita (Frames 0 e um outro qualquer para teste)
        Animation animDir = new Animation();
        animDir.frames.add(Assets.getSprite("entities_1"));
        // animDir.frames.add(Assets.getSprite("entities_2")); // Adicione mais se tiver
        this.animations[1] = animDir;

        // Animação Esquerda (Frame 1)
        Animation animEsq = new Animation();
        animEsq.frames.add(Assets.getSprite("entities_0"));
        this.animations[0] = animEsq;
}
    
    @Override
    public void update(float deltaTime) {
        float moveX = 0;

        // 1. Inputs de Movimento
        if (Input.getKey(KeyEvent.VK_LEFT)) {
            moveX -= runSpeed;
            dir = 0;
        }
        if (Input.getKey(KeyEvent.VK_RIGHT)) {
            moveX += runSpeed;
            dir = 1;
        }
        
        // 2. Gravidade
        velocityY += gravity * deltaTime;
        
        // 3. Pulo (Só pula se estiver no chão)
        if (doesCollide(posX, posY + 1)) {
            if (Input.getKeyDown(KeyEvent.VK_UP) || Input.getKey(KeyEvent.VK_SPACE)) {
                velocityY = (float)-Math.sqrt(2 * jumpHeight * gravity);
            }
        }
        
        // 4. Colisão Horizontal (X)
        float nextX = posX + moveX * deltaTime;
        if (!doesCollide(nextX, posY)) {
            posX = nextX;
        }

        // 5. Colisão Vertical (Y)
        float nextY = posY + velocityY * deltaTime;
        if (!doesCollide(posX, nextY)) {
            posY = nextY;
        } else {
            velocityY = 0; // Para de cair ou subir se bater em algo
        }
        
        // 6. Tiro
        if (Input.getKeyDown(KeyEvent.VK_S)) {
            // Certifique-se de que a classe Bullet existe e está no classpath
            World.addSprite(new Bullet(posX, posY, dir));
        }

        // 7. Câmera segue o jogador
        // Centraliza a câmera levando em conta o tamanho da tela e do personagem
        Renderer.camX = posX - (Renderer.gameWidth / 2) + (width / 2);
        Renderer.camY = posY - (Renderer.gameHeight / 2) + (height / 2);

            if (animations != null && animations[dir] != null) {
                // Se o player estiver se movendo, a gente dá update. 
                // Se estiver parado, podemos dar reset() ou apenas não dar update.
                animations[dir].update(deltaTime);
            }
    }
    
    /**
     * CORREÇÃO VISUAL:
     * Sobrescrevemos o render para desenhar o player na posição correta
     * em relação à câmera do Renderer.
     */
    @Override
    public void render(Graphics g) {
        int screenX = (int) (posX - Renderer.camX);
        int screenY = (int) (posY - Renderer.camY);

        if (animations[dir] != null) {
            BufferedImage frame = animations[dir].getImage();
            g.drawImage(frame, screenX, screenY, (int)width, (int)height, null);
        }
    }
    
    @Override
    public boolean doesCollide(float x, float y) {
        // Mantemos uma margem pequena nas laterais e no topo para não enganchar
        float sideMargin = 2; 
        // Na parte de baixo, usamos uma margem quase zero (ou 0.1) para precisão total no chão
        float bottomMargin = 0; 
        
        boolean topLeft     = World.isSolid(x + sideMargin, y);
        boolean topRight    = World.isSolid(x + width - sideMargin, y);
        
        // Aqui está o segredo: usar y + height SEM tirar margem (ou tirando quase nada)
        boolean bottomLeft  = World.isSolid(x + sideMargin, y + height - bottomMargin);
        boolean bottomRight = World.isSolid(x + width - sideMargin, y + height - bottomMargin);

        return topLeft || topRight || bottomLeft || bottomRight;
    }
}