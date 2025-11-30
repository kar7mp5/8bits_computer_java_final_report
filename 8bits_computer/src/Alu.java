import utils.BitUtils;
import utils.GateUtils;

import java.util.Arrays;

public class Alu {
    public static int[] alu1Bit(int a, int b, int cin, int[] opcode, int prevB, int nextB, int bitIndex) {
        int op0 = opcode[0], op1 = opcode[1], op2 = opcode[2];

        int bSub = GateUtils.xorGate(b, op0);
        int sumXor1 = GateUtils.xorGate(a, bSub);
        int resultAdd = GateUtils.xorGate(sumXor1, cin);
        int carry1 = GateUtils.andGate(a, bSub);
        int carry2 = GateUtils.andGate(sumXor1, cin);
        int coutAddSub = GateUtils.orGate(carry1, carry2);

        int resultSub = resultAdd;
        int resultAnd = GateUtils.andGate(a, b);
        int resultOr = GateUtils.orGate(a, b);
        int resultXor = GateUtils.xorGate(a, b);

        int resultShl = 0, coutShl = coutAddSub;
        if (op0 == 1 && op1 == 0 && op2 == 1) { // 0b101
            resultShl = (bitIndex > 0) ? prevB : cin;
            coutShl = b;
        }

        int resultShr = 0, coutShr = coutAddSub;
        if (op0 == 0 && op1 == 1 && op2 == 1) { // 0b011
            resultShr = (bitIndex < 7) ? nextB : cin;
            coutShr = (bitIndex == 0) ? b : cin;
        }

        int selAdd = GateUtils.andGate(GateUtils.andGate(GateUtils.notGate(op2), GateUtils.notGate(op1)), GateUtils.notGate(op0));
        int selSub = GateUtils.andGate(GateUtils.andGate(GateUtils.notGate(op2), GateUtils.notGate(op1)), op0);
        int selAnd = GateUtils.andGate(GateUtils.andGate(GateUtils.notGate(op2), op1), GateUtils.notGate(op0));
        int selOr = GateUtils.andGate(GateUtils.andGate(GateUtils.notGate(op2), op1), op0);
        int selXor = GateUtils.andGate(GateUtils.andGate(op2, GateUtils.notGate(op1)), GateUtils.notGate(op0));
        int selShl = GateUtils.andGate(GateUtils.andGate(op2, GateUtils.notGate(op1)), op0);
        int selShr = GateUtils.andGate(GateUtils.andGate(op2, op1), GateUtils.notGate(op0));

        int result = GateUtils.orGate(GateUtils.orGate(GateUtils.orGate(GateUtils.orGate(GateUtils.orGate(GateUtils.orGate(
                                                        GateUtils.andGate(resultAdd, selAdd),
                                                        GateUtils.andGate(resultSub, selSub)),
                                                GateUtils.andGate(resultAnd, selAnd)),
                                        GateUtils.andGate(resultOr, selOr)),
                                GateUtils.andGate(resultXor, selXor)),
                        GateUtils.andGate(resultShl, selShl)),
                GateUtils.andGate(resultShr, selShr));

        int cout = (selShl == 1) ? coutShl : ((selShr == 1) ? coutShr : coutAddSub);

        return new int[]{result, cout};
    }

    public static Object[] alu8Bit(int[] a, int[] b, int[] opcode) {
        int[] result = new int[8];
        int cout = 0;
        for (int i = 0; i < 8; i++) {
            int prevB = (i > 0) ? b[i - 1] : 0;
            int nextB = (i < 7) ? b[i + 1] : 0;
            int cin = (i == 0) ? opcode[0] : cout;
            int[] resCout = alu1Bit(a[i], b[i], cin, opcode, prevB, nextB, i);
            result[i] = resCout[0];
            cout = resCout[1];
        }
        int zero = (Arrays.stream(result).anyMatch(bit -> bit != 0)) ? 0 : 1;
        int aInt = BitUtils.bitsToInt(a);
        int bInt = BitUtils.bitsToInt(b);
        int greater = (aInt > bInt) ? 1 : 0;
        int less = (aInt < bInt) ? 1 : 0;
        return new Object[]{result, cout, zero, greater, less};
    }
}