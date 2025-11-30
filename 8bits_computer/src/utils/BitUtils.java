package utils;

public class BitUtils {
    public static int bitsToInt(int[] bits) {
        int value = 0;
        for (int i = 0; i < bits.length; i++) {
            value += bits[i] * (1 << i);
        }
        return value;
    }

    public static int[] intToBits8(int value) {
        value = value & 0xFF; // Limit to 0-255
        int[] bits = new int[8];
        for (int i = 0; i < 8; i++) {
            bits[i] = (value >> i) & 1;
        }
        return bits;
    }

    public static int[] intToBits4(int value) {
        value = value & 0x0F; // Limit to 0-15
        int[] bits = new int[4];
        for (int i = 0; i < 4; i++) {
            bits[i] = (value >> i) & 1;
        }
        return bits;
    }
}