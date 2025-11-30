public class Memory {
    public int[] ram = new int[512];

    public Memory(String program) {
        java.util.Arrays.fill(ram, 0); // reset memory to 0
        parseProgram(program);
        ram[15] = 1; // initial direction right
        ram[10] = 3; // initial snake head x
        ram[11] = 4; // initial snake head y
        ram[18] = 0; // score
        ram[19] = (int) (Math.random() * 64); // initial food position
        // Initial snake body
        ram[224 + 4] = (1 << 5) | (1 << 4) | (1 << 3); // snake at (3,4), (4,4), (5,4)
    }

    private void parseProgram(String inputStr) {
        String[] instructions = inputStr.split(";");
        int addr = 0;
        for (String instr : instructions) {
            instr = instr.trim();
            if (instr.isEmpty()) continue;
            String[] parts = instr.split("\\s+");
            String op = parts[0].toUpperCase();
            int opcode = InstructionSet.getOpcode(op);
            int operand = 0;
            if (parts.length > 1) {
                operand = Integer.parseInt(parts[1]);
            }

            // NOTE: Here is bug.....
            // Command input is opposite now,,,,,,,
            // Need to change this code
//             ram[addr] = (opcode << 4) | ((operand >> 4) & 0x0F);
            // ram[addr + 1] = operand & 0xFF;
             ram[addr] = ((operand & 0xF0) | (opcode & 0x0F));
            // NOTE: This part is not bug, maybe Instruction decoding problem...
            System.out.println(ram[addr]);
            ram[addr + 1] = operand & 0xFF;
            addr += 2;
            if (addr >= 512) break;
        }
    }
}