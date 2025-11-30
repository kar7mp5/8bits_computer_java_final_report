package utils;

public class GateUtils {
    public static int notGate(int a) {
        return (a == 0) ? 1 : 0;
    }

    public static int andGate(int a, int b) {
        return (a == 1 && b == 1) ? 1 : 0;
    }

    public static int orGate(int a, int b) {
        return (a == 1 || b == 1) ? 1 : 0;
    }

    public static int xorGate(int a, int b) {
        return (a != b) ? 1 : 0;
    }

    public static int norGate(int a, int b) {
        return notGate(orGate(a, b));
    }
}