import utils.BitUtils;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

public class DisplayPanel {
    private CpuSimulator cpu;
    private int ledRadius = 12;
    private int ledSpacing = 30;
    private int rowSpacing = 40;
    private int startX = 150;
    private int startY = 50;
    private String[] labels = {"Clock", "PC [7:0]", "MAR [7:0]", "IR [7:0]", "A [7:0]", "B [7:0]", "Bus [7:0]", "Out [7:0]", "Carry", "Zero", "Greater", "Less"};
    private int[] ledCounts = {1, 8, 8, 8, 8, 8, 8, 8, 1, 1, 1, 1};
    private int graphicX = 900;
    private int graphicY = 100;
    private int pixelSize = 10;
    private int graphicWidth = 8;
    private int graphicHeight = 8;
    private int graphicStartAddr = 224; // 0xE0
    private int bytesPerRow = 8;
    private int rowsPerPage = 8;
    private int maxPages = (512 / (bytesPerRow * rowsPerPage));
    private Font FONT = new Font("Arial", Font.PLAIN, 18);
    private Font MONITOR_FONT = new Font("Courier", Font.PLAIN, 16);

    public DisplayPanel(CpuSimulator cpu) {
        this.cpu = cpu;
    }

    public void drawScreen(Graphics2D g, int cycleCount, boolean paused, int simClock, int memoryPage, double currentCycleDuration) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 1200, 1000);

        // LED display
        for (int row = 0; row < labels.length; row++) {
            g.setFont(FONT);
            g.setColor(Color.WHITE);
            g.drawString(labels[row], 20, startY + row * rowSpacing);
            for (int i = 0; i < ledCounts[row]; i++) {
                int x = startX + i * ledSpacing;
                int y = startY + row * rowSpacing;
                int state = getLedState(labels[row], i, simClock);
                Color color = (state == 1) ? Color.GREEN : Color.RED;
                g.setColor(color);
                g.fillOval(x - ledRadius, y - ledRadius, 2 * ledRadius, 2 * ledRadius);
            }
        }

        // 7-segment display
        int outDecimal = BitUtils.bitsToInt(cpu.getComp().outReg);
        draw7Segment(g, outDecimal / 100, 850, 500, 1.5);
        draw7Segment(g, (outDecimal / 10) % 10, 900, 500, 1.5);
        draw7Segment(g, outDecimal % 10, 950, 500, 1.5);

        // Monitor display
        int monitorY = 50;
        int monitorX = 500;
        g.setFont(MONITOR_FONT);
        g.setColor(Color.WHITE);
        String[] monitorLines = getMonitorLines(cycleCount, memoryPage);
        for (int i = 0; i < monitorLines.length; i++) {
            g.drawString(monitorLines[i], monitorX, monitorY + i * 20);
        }

        // Graphic memory visualization
        g.setFont(FONT);
        g.setColor(Color.WHITE);
        g.drawString("Graphic Display", graphicX, graphicY - 20);
        for (int row = 0; row < graphicHeight; row++) {
            int addr = graphicStartAddr + row;
            int byteVal = (addr < cpu.getMemory().ram.length) ? cpu.getMemory().ram[addr] : 0;
            int[] rowBits = BitUtils.intToBits8(byteVal);
            for (int col = 0; col < graphicWidth; col++) {
                int pixel = rowBits[7 - col]; // MSB first
                Color color = (pixel == 1) ? Color.WHITE : Color.BLACK;
                g.setColor(color);
                g.fillRect(graphicX + col * pixelSize, graphicY + row * pixelSize, pixelSize, pixelSize);
            }
        }

        // Status bar
        int statusY = 1000 - 100;
        String opName = InstructionSet.opcodeToName(Arrays.copyOfRange(cpu.getComp().ir, 4, 8));
        g.setFont(FONT);
        g.setColor(Color.WHITE);
        g.drawString("Cycle: " + cycleCount + " | Instr: " + opName + " | PC: " + BitUtils.bitsToInt(cpu.getComp().pc) + " | Out: " + outDecimal + " | Speed: " + (currentCycleDuration / 1000) + "s/cycle", 20, statusY);

        if (paused) {
            g.setColor(Color.YELLOW);
            g.drawString("Paused (Press 'p' to resume, 'q' to quit, 'r' to reset, PageUp/PageDown for memory)", 20, statusY + 30);
        } else if (cpu.halted) {
            g.setColor(Color.YELLOW);
            g.drawString("Halted (Press 'r' to reset, 'q' to quit, PageUp/PageDown for memory)", 20, statusY + 30);
        } else {
            g.setColor(Color.YELLOW);
            g.drawString("Running (Press 'p' to pause, 'q' to quit, PageUp/PageDown for memory)", 20, statusY + 30);
        }
    }

    private int getLedState(String label, int i, int simClock) {
        if (label.equals("Clock")) return simClock;
        if (label.equals("PC [7:0]")) return (i < 8) ? cpu.getComp().pc[7 - i] : 0;
        if (label.equals("MAR [7:0]")) return (i < 8) ? cpu.getComp().mar[7 - i] : 0;
        if (label.equals("IR [7:0]")) return cpu.getComp().ir[7 - i];
        if (label.equals("A [7:0]")) return cpu.getComp().aReg[7 - i];
        if (label.equals("B [7:0]")) return cpu.getComp().bReg[7 - i];
        if (label.equals("Bus [7:0]")) return cpu.getComp().bus[7 - i];
        if (label.equals("Out [7:0]")) return cpu.getComp().outReg[7 - i];
        if (label.equals("Carry")) return cpu.getComp().carry;
        if (label.equals("Zero")) return cpu.getComp().zero;
        if (label.equals("Greater")) return cpu.getComp().greater;
        if (label.equals("Less")) return cpu.getComp().less;
        return 0;
    }

    private String[] getMonitorLines(int cycleCount, int memoryPage) {
        List<String> lines = new ArrayList<>();
        lines.add("Cycle: " + cycleCount);
        lines.add("Instruction: " + InstructionSet.opcodeToName(Arrays.copyOfRange(cpu.getComp().ir, 4, 8)));
        lines.add("PC: " + String.format("%02X", BitUtils.bitsToInt(cpu.getComp().pc)) + " (" + BitUtils.bitsToInt(cpu.getComp().pc) + ")");
        lines.add("A: " + String.format("%02X", BitUtils.bitsToInt(cpu.getComp().aReg)) + " (" + BitUtils.bitsToInt(cpu.getComp().aReg) + ")");
        lines.add("B: " + String.format("%02X", BitUtils.bitsToInt(cpu.getComp().bReg)) + " (" + BitUtils.bitsToInt(cpu.getComp().bReg) + ")");
        lines.add("Out: " + String.format("%02X", BitUtils.bitsToInt(cpu.getComp().outReg)) + " (" + BitUtils.bitsToInt(cpu.getComp().outReg) + ")");
        lines.add("Flags: Z=" + cpu.getComp().zero + " G=" + cpu.getComp().greater + " L=" + cpu.getComp().less + " C=" + cpu.getComp().carry);
        lines.add("");
        lines.add("Memory Page: " + memoryPage + " / (Use PageUp/PageDown to navigate)");
        lines.add("RAM (0x" + String.format("%02X", memoryPage * bytesPerRow * rowsPerPage) + "-0x" + String.format("%02X", (memoryPage + 1) * bytesPerRow * rowsPerPage - 1) + "):");

        int startAddr = memoryPage * bytesPerRow * rowsPerPage;
        for (int row = 0; row < rowsPerPage; row++) {
            String rowText = String.format(" %02X: ", startAddr + row * bytesPerRow);
            for (int col = 0; col < bytesPerRow; col++) {
                int addr = startAddr + row * bytesPerRow + col;
                if (addr < 512) {
                    rowText += String.format("%02X ", cpu.getMemory().ram[addr]);
                } else {
                    rowText += " ";
                }
            }
            lines.add(rowText.trim());
        }

        lines.add("");
        lines.add(String.format("Graphic RAM (0x%02X-0x%02X):", graphicStartAddr, graphicStartAddr + 7));
        for (int i = 0; i < 8; i++) {
            int addr = graphicStartAddr + i;
            if (addr < cpu.getMemory().ram.length) {
                lines.add(String.format(" %02X: %02X (%d)", addr, cpu.getMemory().ram[addr], cpu.getMemory().ram[addr]));
            }
        }

        return lines.toArray(new String[0]);
    }

    private void draw7Segment(Graphics2D g, int value, int x, int y, double scale) {
        int[][] sevenSegment = {
                {1, 1, 1, 1, 1, 1, 0}, // 0
                {0, 1, 1, 0, 0, 0, 0}, // 1
                {1, 1, 0, 1, 1, 0, 1}, // 2
                {1, 1, 1, 1, 0, 0, 1}, // 3
                {0, 1, 1, 0, 0, 1, 1}, // 4
                {1, 0, 1, 1, 0, 1, 1}, // 5
                {1, 0, 1, 1, 1, 1, 1}, // 6
                {1, 1, 1, 0, 0, 0, 0}, // 7
                {1, 1, 1, 1, 1, 1, 1}, // 8
                {1, 1, 1, 1, 0, 1, 1}  // 9
        };
        int[] segments = sevenSegment[value % 10];
        int segWidth = (int)(20 * scale);
        int segHeight = (int)(5 * scale);
        int[][][] positions = {
                {{x, y - (int)(20*scale)}, {x + segWidth, y - (int)(20*scale)}}, // Top
                {{x + segWidth, y - (int)(20*scale)}, {x + segWidth, y}}, // Top-right
                {{x + segWidth, y}, {x + segWidth, y + (int)(20*scale)}}, // Bottom-right
                {{x, y + (int)(20*scale)}, {x + segWidth, y + (int)(20*scale)}}, // Bottom
                {{x, y}, {x, y + (int)(20*scale)}}, // Bottom-left
                {{x, y - (int)(20*scale)}, {x, y}}, // Top-left
                {{x, y}, {x + segWidth, y}} // Middle
        };
        for (int i = 0; i < segments.length; i++) {
            Color color = (segments[i] == 1) ? Color.GREEN : new Color(20, 20, 20);
            g.setColor(color);
            int[] start = positions[i][0];
            int[] end = positions[i][1];
            g.setStroke(new BasicStroke(segHeight));
            g.drawLine(start[0], start[1], end[0], end[1]);
        }
        g.setStroke(new BasicStroke(1)); // Reset stroke
    }
}