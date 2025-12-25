package org.graphics;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class Animation {
    public List<BufferedImage> frames = new ArrayList<>();
    private int currentFrame = 0;
    
    private float timer = 0;
    private float speed = 0.2f; // Tempo em segundos para trocar de frame (0.2s = 5 fps)

    public void update(float deltaTime) {
        if (frames.size() <= 1) return; // Não precisa animar se só tiver 1 frame

        timer += deltaTime;
        if (timer >= speed) {
            timer = 0;
            currentFrame++;
            if (currentFrame >= frames.size()) {
                currentFrame = 0;
            }
        }
    }

    public BufferedImage getImage() {
        if (frames.isEmpty()) return null;
        return frames.get(currentFrame);
    }
    
    // Método para resetar a animação quando o player parar
    public void reset() {
        currentFrame = 0;
        timer = 0;
    }
}