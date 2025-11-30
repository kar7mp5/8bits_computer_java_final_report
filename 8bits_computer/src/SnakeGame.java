import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;

public class SnakeGame extends Frame implements KeyListener, Runnable {
    private CpuSimulator cpu;
    private DisplayPanel displayPanel;

    // Clock parameters
    private int cycleCount = 0;
    private int simClock = 0;
    private long cycleStartTicks = System.currentTimeMillis();

    // Key events
    private boolean paused = false;
    private double currentCycleDuration = 200; // faster for game
    private boolean fetchPhase = true;
    private boolean running = true;

    // Display
    private int memoryPage = 0;
    private static final int maxPages = 512 / (8 * 8);

    private Canvas canvas;
    private Thread simulationThread;
    private BufferedImage backBuffer;

    private static final String program = "LDA 0; OUT;"; // STA 224; STA 225; STA 226; STA 227; STA 228; STA 229; STA 230; STA 231; LDA 0; STA 18; OUT; LDA 3; STA 10; LDA 4; STA 11; LDA 1; STA 15; LDA 0; STA 19; LDA 19; ADD 1; STA 19; CMP 64; JNE 15; LDA 0; STA 19; NOP; LDA 10; STA 16; LDA 11; STA 17; LDA 15; CMP 0; JNE 27; LDA 17; SUB 1; STA 17; CMP 255; JE 100; JMP 36; CMP 1; JNE 31; LDA 16; ADD 1; STA 16; CMP 8; JE 100; JMP 36; CMP 2; JNE 35; LDA 17; ADD 1; STA 17; CMP 8; JE 100; JMP 36; LDA 16; SUB 1; STA 16; CMP 255; JE 100; LDA 17; CMP 0; JNE 41; LDA 224; STA 20; JMP 50; CMP 1; JNE 44; LDA 225; STA 20; JMP 50; CMP 2; JNE 47; LDA 226; STA 20; JMP 50; CMP 3; JNE 50; LDA 227; STA 20; JMP 50; CMP 4; JNE 53; LDA 228; STA 20; JMP 50; CMP 5; JNE 56; LDA 229; STA 20; JMP 50; CMP 6; JNE 59; LDA 230; STA 20; JMP 50; LDA 231; STA 20; LDA 16; CMP 0; JNE 63; LDA 128; AND 20; STA 20; CMP 0; JNE 100; LDA 224; SHR 0; STA 224; JMP 86; CMP 1; JNE 68; LDA 64; AND 20; STA 20; CMP 0; JNE 100; LDA 225; SHR 0; STA 225; JMP 86; CMP 2; JNE 73; LDA 32; AND 20; STA 20; CMP 0; JNE 100; LDA 226; SHR 0; STA 226; JMP 86; CMP 3; JNE 78; LDA 16; AND 20; STA 20; CMP 0; JNE 100; LDA 227; SHR 0; STA 227; JMP 86; CMP 4; JNE 83; LDA 8; AND 20; STA 20; CMP 0; JNE 100; LDA 228; SHR 0; STA 228; JMP 86; CMP 5; JNE 88; LDA 4; AND 20; STA 20; CMP 0; JNE 100; LDA 229; SHR 0; STA 229; JMP 86; CMP 6; JNE 93; LDA 2; AND 20; STA 20; CMP 0; JNE 100; LDA 230; SHR 0; STA 230; JMP 86; LDA 1; AND 20; STA 20; CMP 0; JNE 100; LDA 231; SHR 0; STA 231; LDA 16; CMP 0; JNE 103; LDA 128; JMP 119; CMP 1; JNE 106; LDA 64; JMP 119; CMP 2; JNE 109; LDA 32; JMP 119; CMP 3; JNE 112; LDA 16; JMP 119; CMP 4; JNE 115; LDA 8; JMP 119; CMP 5; JNE 118; LDA 4; JMP 119; CMP 6; JNE 121; LDA 2; JMP 119; LDA 1; LDA 17; CMP 0; JNE 125; LDA 224; OR 0; STA 224; JMP 14; CMP 1; JNE 128; LDA 225; OR 0; STA 225; JMP 14; CMP 2; JNE 131; LDA 226; OR 0; STA 226; JMP 14; CMP 3; JNE 134; LDA 227; OR 0; STA 227; JMP 14; CMP 4; JNE 137; LDA 228; OR 0; STA 228; JMP 14; CMP 5; JNE 140; LDA 229; OR 0; STA 229; JMP 14; CMP 6; JNE 143; LDA 230; OR 0; STA 230; JMP 14; LDA 231; OR 0; STA 231; JMP 14; HLT";

    public SnakeGame() {
        setSize(1200, 800);
        setTitle("Snake Game Simulation");
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });

        canvas = new Canvas() {
            @Override
            public void update(Graphics g) {
                paint(g);  // Prevent clearing
            }

            @Override
            public void paint(Graphics g) {
                // Create or resize back buffer
                if (backBuffer == null ||
                        backBuffer.getWidth() != getWidth() ||
                        backBuffer.getHeight() != getHeight()) {
                    backBuffer = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
                }

                Graphics2D bg = backBuffer.createGraphics();
                bg.setColor(Color.BLACK);
                bg.fillRect(0, 0, getWidth(), getHeight());

                displayPanel.drawScreen(bg, cycleCount, paused, simClock, memoryPage, currentCycleDuration);

                bg.dispose();

                // Copy back buffer to screen
                g.drawImage(backBuffer, 0, 0, this);
            }
        };
        add(canvas);
        canvas.setFocusable(true);
        canvas.requestFocusInWindow();
        canvas.requestFocus();

        // Allow key event
        canvas.addKeyListener(this);

        // Bugs
        // setFocusable(true);
        // requestFocusInWindow();
        // addKeyListener(this);

        cpu = new CpuSimulator(program);
        displayPanel = new DisplayPanel(cpu);
        simulationThread = new Thread(this);
        simulationThread.start();

        setVisible(true);
    }

    public void run() {
        while (running) {
            if (!paused && !cpu.halted) {
                long currentTicks = System.currentTimeMillis();
                if (currentTicks - cycleStartTicks >= currentCycleDuration / 2) {
                    simClock = 1 - simClock;
                    cycleStartTicks = currentTicks;
                    if (simClock == 0) {
                        resetPrevClocks();
                    }
                    if (simClock == 1) {
                        cycleCount++;
                        if (fetchPhase) {
                            cpu.fetch(simClock);
                            fetchPhase = false;
                        } else {
                            cpu.decodeExecute(simClock, cycleCount);
                            fetchPhase = true;
                        }
                    }
                }
            }
            canvas.repaint();
            try {
                Thread.sleep(16); // ~60 FPS
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void resetPrevClocks() {
        for (Map<String, Integer> state : cpu.getComp().aStates) {
            state.put("prev_clock", 0);
        }
        for (Map<String, Integer> state : cpu.getComp().bStates) {
            state.put("prev_clock", 0);
        }
        for (Map<String, Integer> state : cpu.getComp().outStates) {
            state.put("prev_clock", 0);
        }
        for (Map<String, Integer> state : cpu.getComp().pcStates) {
            state.put("prev_clock", 0);
        }
        for (Map<String, Integer> state : cpu.getComp().marStates) {
            state.put("prev_clock", 0);
        }
        for (Map<String, Integer> state : cpu.getComp().irStates) {
            state.put("prev_clock", 0);
        }
    }

    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        System.out.println(key);
        if (key == KeyEvent.VK_R) {
            cpu = new CpuSimulator(program);
            cycleCount = 0;
            simClock = 0;
            cycleStartTicks = System.currentTimeMillis();
            paused = false;
            fetchPhase = true;
            memoryPage = 0;
        } else if (key == KeyEvent.VK_P) {
            paused = !paused;
        } else if (key == KeyEvent.VK_Q) {
            running = false;
            System.exit(0);
        } else if (key == KeyEvent.VK_EQUALS || key == KeyEvent.VK_ADD) {
            currentCycleDuration += 50;
        } else if (key == KeyEvent.VK_MINUS || key == KeyEvent.VK_SUBTRACT) {
            currentCycleDuration = Math.max(50, currentCycleDuration - 50);
        } else if (key == KeyEvent.VK_PAGE_UP) {
            memoryPage = Math.max(0, memoryPage - 1);
        } else if (key == KeyEvent.VK_PAGE_DOWN) {
            memoryPage = Math.min(maxPages - 1, memoryPage + 1);
        } else if (key == KeyEvent.VK_UP) {
            cpu.getMemory().ram[15] = 0;
        } else if (key == KeyEvent.VK_RIGHT) {
            cpu.getMemory().ram[15] = 1;
        } else if (key == KeyEvent.VK_DOWN) {
            cpu.getMemory().ram[15] = 2;
        } else if (key == KeyEvent.VK_LEFT) {
            cpu.getMemory().ram[15] = 3;
        }
    }

    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        new SnakeGame();
    }
}