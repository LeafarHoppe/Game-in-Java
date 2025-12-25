package org.object;

import org.graphics.Animation;
import org.graphics.Assets;

public class Platform extends Sprite {

    public Platform(float posX, float posY, float width, float height) {
        super(posX, posY);
        this.width = width;
        this.height = height;

        // Inicializamos o array de animações apenas UMA VEZ aqui no construtor
        this.animations = new Animation[1]; 
        
        Animation staticTexture = new Animation();
        // Use o índice correto da sua spritesheet para o bloco de plataforma
        // Se entities_16 for o seu bloco de terra/pedra:
        staticTexture.frames.add(Assets.getSprite("entities_16"));
        
        this.animations[0] = staticTexture;
        this.currentAnimation = 0;
    }
    
    // Removi o método render() daqui porque o Sprite.render() já faz 
    // o trabalho de desenhar a imagem na posição correta da câmera.
}