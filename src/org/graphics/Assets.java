package org.graphics;

import java.awt.image.BufferedImage;
import java.awt.image.RasterFormatException;
import java.util.HashMap;
import java.util.Map;
import java.io.IOException;

/**
 * Gerenciador de Ativos (Assets)
 * Responsável por carregar, fatiar e armazenar todas as imagens do jogo na RAM.
 */
public class Assets {
    
    // Armazena os recortes (sub-imagens) identificados por uma String única
    private static final Map<String, BufferedImage> sprites = new HashMap<>();

    /**
     * Carrega uma folha de sprites (Spritesheet) e a divide em uma grade.
     * * @param name   Prefixo para os sprites (ex: "entities")
     * @param path   Caminho no projeto (ex: "/resources/images/spritesheet.png")
     * @param width  Largura de cada quadro (ex: 16)
     * @param height Altura de cada quadro (ex: 16)
     */
    public static void loadSpritesheet(String name, String path, int width, int height) {
        try {
            BufferedImage sheet = Renderer.loadImage(path);
            
            if (sheet == null) {
                throw new IOException("Falha ao ler o arquivo: " + path);
            }

            int cols = sheet.getWidth() / width;
            int rows = sheet.getHeight() / height;

            for (int y = 0; y < rows; y++) {
                for (int x = 0; x < cols; x++) {
                    // Calcula o índice sequencial (0, 1, 2...)
                    int index = x + (y * cols);
                    
                    // Recorta a região específica da imagem mestre
                    BufferedImage subImage = sheet.getSubimage(x * width, y * height, width, height);
                    
                    // Salva no dicionário (Ex: "entities_0", "entities_8", etc.)
                    sprites.put(name + "_" + index, subImage);
                }
            }
            System.out.println("Assets: Spritesheet '" + name + "' carregada com sucesso (" + (cols * rows) + " frames).");
            
        } catch (IOException e) {
            System.err.println("ERRO CRÍTICO: Não foi possível carregar a spritesheet em: " + path);
            e.printStackTrace();
        } catch (RasterFormatException e) {
            System.err.println("ERRO: As dimensões de corte (w/h) são maiores que a imagem original!");
        }
    }

    /**
     * Recupera um sprite específico da memória.
     * @param key O nome identificador (ex: "entities_0")
     * @return BufferedImage do sprite ou null se não existir.
     */
    public static BufferedImage getSprite(String key) {
        if (!sprites.containsKey(key)) {
            System.err.println("AVISO: O sprite '" + key + "' não foi encontrado no banco de Assets!");
            return null;
        }
        return sprites.get(key);
    }
    
    /**
     * Limpa a memória (útil para troca de fases ou reset do jogo)
     */
    public static void clear() {
        sprites.clear();
    }
}