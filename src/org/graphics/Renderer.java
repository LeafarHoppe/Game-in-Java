package org.graphics;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.awt.image.VolatileImage;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.game.Game;
import org.input.Input;
import org.world.World;

public class Renderer {
    private static Canvas canvas;
    private static Frame frame;
    
    private static int canvasWidth= 0, canvasHeight = 0;
    
    private static final int GAME_WIDTH = 400;
    private static final int GAME_HEIGHT = 250;
    
    public static int gameWidth = 0;
    public static int gameHeight = 0;
    
    private static long lastFpsCheck = 0;
    private static long currentFPS = 0;
    private static int totalFrames = 0;
    
    private static int targetFPS = 60;
    private static int targetTime = 1000000000 / targetFPS;
    
    public static float camX;
    public static float camY;
    
    private static void getBestSize(){
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        Dimension screenSize = toolkit.getScreenSize();
        
        boolean done = false;
        while(!done){
            canvasWidth += GAME_WIDTH;
            canvasHeight += GAME_HEIGHT;
            
            if(canvasWidth > screenSize.width || canvasHeight > screenSize.height){
                canvasWidth -= GAME_WIDTH;
                canvasHeight -= GAME_HEIGHT;
                done = true;
            }
        }
        int xDiff = screenSize.width - canvasWidth;
        int yDiff = screenSize.height - canvasHeight;
        int factor = canvasWidth / GAME_WIDTH;
        
        gameWidth = canvasWidth / factor + xDiff/factor;
        gameHeight = canvasHeight / factor + yDiff/factor;
        canvasWidth = gameWidth * factor;
        canvasHeight = gameHeight * factor;
        
        System.out.println("GameSize: "+ gameWidth + "x" + gameHeight);
    }
    
    private static void makeFullscreen() {
        GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = env.getDefaultScreenDevice();
        if(gd.isFullScreenSupported()){
            frame.setUndecorated(true);
            //gd.setFullScreenWindow(frame);
        }
    }
    public static void init(){
        getBestSize();
        frame = new Frame();
        canvas = new Canvas(); 
        // No seu método main ou init
        Assets.loadSpritesheet("entities", "/resources/images/spritesheet.png", 16, 16);
        canvas.setPreferredSize(new Dimension(canvasWidth, canvasHeight));
        frame.add(canvas);
        makeFullscreen();
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.addWindowListener(new WindowAdapter(){
            public void windowClosing(WindowEvent e){Game.quit();}});
        
        // --- ADICIONE ESTAS LINHAS AQUI ---
        canvas.setFocusable(true); // Permite que o canvas receba foco
        canvas.addKeyListener(new Input());
        // ----------------------------------

        frame.setVisible(true);
        
        // --- E ESTA LINHA DEPOIS DO SETVISIBLE ---
        canvas.requestFocus(); // Garante que o foco comece no jogo
        // ------------------------------------------

        startRendering();
    }
    
    private static void startRendering() {
        Thread thread = new Thread(){
            public void run(){  
                GraphicsConfiguration gc = canvas.getGraphicsConfiguration();
                VolatileImage vImage = gc.createCompatibleVolatileImage(gameWidth, gameHeight);
                
                while(true){
                    long startTime = System.nanoTime();
                    float deltaTime = 1.0f / targetFPS;
                    //FPS COUNTER
                    totalFrames++;
                    if(System.nanoTime() > lastFpsCheck + 1000000000){
                        lastFpsCheck = System.nanoTime();
                        currentFPS = totalFrames;
                        totalFrames = 0;
                        System.out.println("FPS: "+currentFPS);
                    }
                    if(vImage.validate(gc) == VolatileImage.IMAGE_INCOMPATIBLE){
                        vImage = gc.createCompatibleVolatileImage(gameWidth, gameHeight);
                    }
                    Graphics g = vImage.getGraphics();
                    
                    g.setColor(new Color(135, 206, 235)); // Cor "Sky Blue"
                    g.fillRect(0, 0, gameWidth, gameHeight);
                    
                    //UPDATE STUFF
                    World.update(deltaTime);
                    Input.finishInput();
                    //RENDER STUFF
                    World.render(g);
                    //Draw FPS counter
                    g.setColor(Color.yellow);
                    g.drawString("FPS: "+ currentFPS, 15, 15);
                    
                    g.dispose();
                    g = canvas.getGraphics();
                    g.drawImage(vImage,0,0,canvasWidth,canvasHeight, null);
                    g.dispose();
                    
                    long totalTime = System.nanoTime() - startTime;
                    
                    if(totalTime < targetTime){
                        try {
                            Thread.sleep((targetTime - totalTime) / 1000000);
                        } catch (InterruptedException ex) {
                            Logger.getLogger(Renderer.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    }
                    
                }
            }
        };
        thread.setName("Rendering Thread");
        thread.start();
    }
    
    public static BufferedImage loadImage(String path) throws IOException {
        // Tenta carregar o recurso
        java.net.URL url = Renderer.class.getResource(path);
        
        if (url == null) {
            // Isso vai imprimir no console o caminho que deu erro
            System.err.println("ERRO: O arquivo nao foi encontrado no caminho: " + path);
            System.err.println("Verifique se a pasta 'resources' esta dentro da pasta 'bin' ou 'src'.");
            return null; 
        }
        
        return javax.imageio.ImageIO.read(url);
    }

}
