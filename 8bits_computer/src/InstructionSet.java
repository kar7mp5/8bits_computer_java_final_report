import java.util.HashMap;
import java.util.Map;

public class InstructionSet {
    private static Map<String, String> opMap = new HashMap<>();

    static {
        opMap.put("0000", "NOP");
        opMap.put("1000", "LDA");
        opMap.put("0100", "STA");
        opMap.put("1100", "ADD");
        opMap.put("0010", "SUB");
        opMap.put("1010", "OUT");
        opMap.put("0110", "JMP");
        opMap.put("1110", "HLT");
        opMap.put("0001", "CMP");
        opMap.put("1001", "JE");
        opMap.put("0101", "JNE");
        opMap.put("1101", "STG");
        opMap.put("0011", "OR");
        opMap.put("0111", "AND");
        opMap.put("1011", "XOR");
        opMap.put("1111", "SHR");
    }

    public static String opcodeToName(int[] opcode) {
        String key = "" + opcode[0] + opcode[1] + opcode[2] + opcode[3];
        return opMap.getOrDefault(key, "UNKNOWN");
    }

    public static int getOpcode(String op) {
        Map<String, Integer> map = new HashMap<>();
        map.put("NOP", 0b0000);
        map.put("LDA", 0b1000);
        map.put("STA", 0b0100);
        map.put("ADD", 0b1100);
        map.put("SUB", 0b0010);
        map.put("OUT", 0b1010);
        map.put("JMP", 0b0110);
        map.put("HLT", 0b1110);
        map.put("CMP", 0b0001);
        map.put("JE", 0b1001);
        map.put("JNE", 0b0101);
        map.put("STG", 0b1101);
        map.put("OR", 0b0011);
        map.put("AND", 0b0111);
        map.put("XOR", 0b1011);
        map.put("SHR", 0b1111);
        return map.getOrDefault(op.toUpperCase(), 0);
    }
}