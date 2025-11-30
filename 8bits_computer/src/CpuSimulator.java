import utils.BitUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class CpuSimulator {
    private Memory memory;
    private CpuComponents comp;
    public boolean halted = false;
    public int fullInstr = 0;

    // THis is main okay?
    public CpuSimulator(String program) {
        memory = new Memory(program);
        comp = new CpuComponents();
    }

    // Fetch
    public void fetch(int simClock) {
        Object[] marUpdate = CpuComponents.dFlipFlop8BitUpdate(comp.pc, simClock, comp.marStates);
        comp.mar = (int[]) marUpdate[0];
        comp.marStates = (List<Map<String, Integer>>) marUpdate[2];

        int addr = BitUtils.bitsToInt(comp.mar) * 2;
        if (addr >= 0 && addr < memory.ram.length - 1) {
            int highByte = memory.ram[addr];
            int lowByte = memory.ram[addr + 1];
            fullInstr = (highByte << 8) | lowByte;
            comp.bus = BitUtils.intToBits8(highByte);
        } else {
            comp.bus = new int[8];
        }

        Object[] irUpdate = CpuComponents.dFlipFlop8BitUpdate(comp.bus, simClock, comp.irStates);
        comp.ir = (int[]) irUpdate[0];
        comp.irStates = (List<Map<String, Integer>>) irUpdate[2];

        int pcVal = BitUtils.bitsToInt(comp.pc);
        int[] newPc = BitUtils.intToBits8((pcVal + 1) % 256);
        Object[] pcUpdate = CpuComponents.dFlipFlop8BitUpdate(newPc, simClock, comp.pcStates);
        comp.pc = (int[]) pcUpdate[0];
        comp.pcStates = (List<Map<String, Integer>>) pcUpdate[2];
    }

    // Decode execute
    public void decodeExecute(int simClock, int cycleCount) {
        if (halted) return;

        int[] opcode = Arrays.copyOfRange(comp.ir, 0, 4);
        // TODO: Bug...
//        int operand = (fullInstr << 4) | ((fullInstr >> 4) & 0x0F); // ((fullInstr >> 4) & 0x0F) << 4 | (fullInstr & 0x0F);
         int operand = fullInstr & 0xFF;
        String opName = InstructionSet.opcodeToName(opcode);
        System.out.printf("Cycle %d: PC=%d, IR=0x%02X, Opcode=%s, Operand=%d, A=%d, Out=%d, Zero=%d, Greater=%d, Less=%d%n",
            cycleCount,
            BitUtils.bitsToInt(comp.pc),
            BitUtils.bitsToInt(comp.ir),
            opName,
            operand,
            BitUtils.bitsToInt(comp.aReg),
            BitUtils.bitsToInt(comp.outReg),
            comp.zero,
            comp.greater,
            comp.less
        );

        if (opName.equals("NOP")) {
            // pass
        } else if (opName.equals("LDA")) {
            Object[] marUpdate = CpuComponents.dFlipFlop8BitUpdate(BitUtils.intToBits8(operand), simClock, comp.marStates);
            comp.mar = (int[]) marUpdate[0];
            comp.marStates = (List<Map<String, Integer>>) marUpdate[2];
            int addr = BitUtils.bitsToInt(comp.mar);
            if (addr >= 0 && addr < memory.ram.length) {
                comp.bus = BitUtils.intToBits8(memory.ram[addr]);
            }
            Object[] aUpdate = CpuComponents.dFlipFlop8BitUpdate(comp.bus, simClock, comp.aStates);
            comp.aReg = (int[]) aUpdate[0];
            comp.aStates = (List<Map<String, Integer>>) aUpdate[2];
        } else if (opName.equals("STA") || opName.equals("STG")) {
            Object[] marUpdate = CpuComponents.dFlipFlop8BitUpdate(BitUtils.intToBits8(operand), simClock, comp.marStates);
            comp.mar = (int[]) marUpdate[0];
            comp.marStates = (List<Map<String, Integer>>) marUpdate[2];
            int addr = BitUtils.bitsToInt(comp.mar);
            if (addr >= 0 && addr < memory.ram.length) {
                comp.bus = Arrays.copyOf(comp.aReg, comp.aReg.length);
                memory.ram[addr] = BitUtils.bitsToInt(comp.bus) & 0xFF;
                if (opName.equals("STG")) {
                    System.out.println("STG: Wrote " + BitUtils.bitsToInt(comp.bus) + " to RAM[" + String.format("%02X", addr) + "]");
                }
            }
        } else if (opName.equals("ADD")) {
            Object[] marUpdate = CpuComponents.dFlipFlop8BitUpdate(BitUtils.intToBits8(operand), simClock, comp.marStates);
            comp.mar = (int[]) marUpdate[0];
            comp.marStates = (List<Map<String, Integer>>) marUpdate[2];
            int addr = BitUtils.bitsToInt(comp.mar);
            if (addr >= 0 && addr < memory.ram.length) {
                comp.bus = BitUtils.intToBits8(memory.ram[addr]);
                Object[] bUpdate = CpuComponents.dFlipFlop8BitUpdate(comp.bus, simClock, comp.bStates);
                comp.bReg = (int[]) bUpdate[0];
                comp.bStates = (List<Map<String, Integer>>) bUpdate[2];
                Object[] aluResult = Alu.alu8Bit(comp.aReg, comp.bReg, new int[]{0, 0, 0});
                int[] res = (int[]) aluResult[0];
                comp.carry = (int) aluResult[1];
                comp.zero = (int) aluResult[2];
                comp.greater = (int) aluResult[3];
                comp.less = (int) aluResult[4];
                Object[] aUpdate = CpuComponents.dFlipFlop8BitUpdate(res, simClock, comp.aStates);
                comp.aReg = (int[]) aUpdate[0];
                comp.aStates = (List<Map<String, Integer>>) aUpdate[2];
            }
        } else if (opName.equals("SUB")) {
            Object[] marUpdate = CpuComponents.dFlipFlop8BitUpdate(BitUtils.intToBits8(operand), simClock, comp.marStates);
            comp.mar = (int[]) marUpdate[0];
            comp.marStates = (List<Map<String, Integer>>) marUpdate[2];
            int addr = BitUtils.bitsToInt(comp.mar);
            if (addr >= 0 && addr < memory.ram.length) {
                comp.bus = BitUtils.intToBits8(memory.ram[addr]);
                Object[] bUpdate = CpuComponents.dFlipFlop8BitUpdate(comp.bus, simClock, comp.bStates);
                comp.bReg = (int[]) bUpdate[0];
                comp.bStates = (List<Map<String, Integer>>) bUpdate[2];
                Object[] aluResult = Alu.alu8Bit(comp.aReg, comp.bReg, new int[]{1, 0, 0});
                int[] res = (int[]) aluResult[0];
                comp.carry = (int) aluResult[1];
                comp.zero = (int) aluResult[2];
                comp.greater = (int) aluResult[3];
                comp.less = (int) aluResult[4];
                Object[] aUpdate = CpuComponents.dFlipFlop8BitUpdate(res, simClock, comp.aStates);
                comp.aReg = (int[]) aUpdate[0];
                comp.aStates = (List<Map<String, Integer>>) aUpdate[2];
            }
        } else if (opName.equals("CMP")) {
            Object[] marUpdate = CpuComponents.dFlipFlop8BitUpdate(BitUtils.intToBits8(operand), simClock, comp.marStates);
            comp.mar = (int[]) marUpdate[0];
            comp.marStates = (List<Map<String, Integer>>) marUpdate[2];
            int addr = BitUtils.bitsToInt(comp.mar);
            if (addr >= 0 && addr < memory.ram.length) {
                comp.bus = BitUtils.intToBits8(memory.ram[addr]);
                Object[] bUpdate = CpuComponents.dFlipFlop8BitUpdate(comp.bus, simClock, comp.bStates);
                comp.bReg = (int[]) bUpdate[0];
                comp.bStates = (List<Map<String, Integer>>) bUpdate[2];
                Object[] aluResult = Alu.alu8Bit(comp.aReg, comp.bReg, new int[]{1, 0, 0});
                comp.zero = (int) aluResult[2];
                comp.greater = (int) aluResult[3];
                comp.less = (int) aluResult[4];
            }
        } else if (opName.equals("OR")) {
            Object[] marUpdate = CpuComponents.dFlipFlop8BitUpdate(BitUtils.intToBits8(operand), simClock, comp.marStates);
            comp.mar = (int[]) marUpdate[0];
            comp.marStates = (List<Map<String, Integer>>) marUpdate[2];
            int addr = BitUtils.bitsToInt(comp.mar);
            if (addr >= 0 && addr < memory.ram.length) {
                comp.bus = BitUtils.intToBits8(memory.ram[addr]);
                Object[] bUpdate = CpuComponents.dFlipFlop8BitUpdate(comp.bus, simClock, comp.bStates);
                comp.bReg = (int[]) bUpdate[0];
                comp.bStates = (List<Map<String, Integer>>) bUpdate[2];
                Object[] aluResult = Alu.alu8Bit(comp.aReg, comp.bReg, new int[]{1, 1, 0});
                int[] res = (int[]) aluResult[0];
                comp.carry = (int) aluResult[1];
                comp.zero = (int) aluResult[2];
                comp.greater = (int) aluResult[3];
                comp.less = (int) aluResult[4];
                Object[] aUpdate = CpuComponents.dFlipFlop8BitUpdate(res, simClock, comp.aStates);
                comp.aReg = (int[]) aUpdate[0];
                comp.aStates = (List<Map<String, Integer>>) aUpdate[2];
            }
        } else if (opName.equals("AND")) {
            Object[] marUpdate = CpuComponents.dFlipFlop8BitUpdate(BitUtils.intToBits8(operand), simClock, comp.marStates);
            comp.mar = (int[]) marUpdate[0];
            comp.marStates = (List<Map<String, Integer>>) marUpdate[2];
            int addr = BitUtils.bitsToInt(comp.mar);
            if (addr >= 0 && addr < memory.ram.length) {
                comp.bus = BitUtils.intToBits8(memory.ram[addr]);
                Object[] bUpdate = CpuComponents.dFlipFlop8BitUpdate(comp.bus, simClock, comp.bStates);
                comp.bReg = (int[]) bUpdate[0];
                comp.bStates = (List<Map<String, Integer>>) bUpdate[2];
                Object[] aluResult = Alu.alu8Bit(comp.aReg, comp.bReg, new int[]{0, 1, 0});
                int[] res = (int[]) aluResult[0];
                comp.carry = (int) aluResult[1];
                comp.zero = (int) aluResult[2];
                comp.greater = (int) aluResult[3];
                comp.less = (int) aluResult[4];
                Object[] aUpdate = CpuComponents.dFlipFlop8BitUpdate(res, simClock, comp.aStates);
                comp.aReg = (int[]) aUpdate[0];
                comp.aStates = (List<Map<String, Integer>>) aUpdate[2];
            }
        } else if (opName.equals("XOR")) {
            Object[] marUpdate = CpuComponents.dFlipFlop8BitUpdate(BitUtils.intToBits8(operand), simClock, comp.marStates);
            comp.mar = (int[]) marUpdate[0];
            comp.marStates = (List<Map<String, Integer>>) marUpdate[2];
            int addr = BitUtils.bitsToInt(comp.mar);
            if (addr >= 0 && addr < memory.ram.length) {
                comp.bus = BitUtils.intToBits8(memory.ram[addr]);
                Object[] bUpdate = CpuComponents.dFlipFlop8BitUpdate(comp.bus, simClock, comp.bStates);
                comp.bReg = (int[]) bUpdate[0];
                comp.bStates = (List<Map<String, Integer>>) bUpdate[2];
                Object[] aluResult = Alu.alu8Bit(comp.aReg, comp.bReg, new int[]{0, 0, 1});
                int[] res = (int[]) aluResult[0];
                comp.carry = (int) aluResult[1];
                comp.zero = (int) aluResult[2];
                comp.greater = (int) aluResult[3];
                comp.less = (int) aluResult[4];
                Object[] aUpdate = CpuComponents.dFlipFlop8BitUpdate(res, simClock, comp.aStates);
                comp.aReg = (int[]) aUpdate[0];
                comp.aStates = (List<Map<String, Integer>>) aUpdate[2];
            }
        } else if (opName.equals("SHR")) {
            Object[] marUpdate = CpuComponents.dFlipFlop8BitUpdate(BitUtils.intToBits8(operand), simClock, comp.marStates);
            comp.mar = (int[]) marUpdate[0];
            comp.marStates = (List<Map<String, Integer>>) marUpdate[2];
            int addr = BitUtils.bitsToInt(comp.mar);
            if (addr >= 0 && addr < memory.ram.length) {
                comp.bus = BitUtils.intToBits8(memory.ram[addr]);
                Object[] bUpdate = CpuComponents.dFlipFlop8BitUpdate(comp.bus, simClock, comp.bStates);
                comp.bReg = (int[]) bUpdate[0];
                comp.bStates = (List<Map<String, Integer>>) bUpdate[2];
                Object[] aluResult = Alu.alu8Bit(comp.aReg, comp.bReg, new int[]{0, 1, 1});
                int[] res = (int[]) aluResult[0];
                comp.carry = (int) aluResult[1];
                comp.zero = (int) aluResult[2];
                comp.greater = (int) aluResult[3];
                comp.less = (int) aluResult[4];
                Object[] aUpdate = CpuComponents.dFlipFlop8BitUpdate(res, simClock, comp.aStates);
                comp.aReg = (int[]) aUpdate[0];
                comp.aStates = (List<Map<String, Integer>>) aUpdate[2];
            }
        } else if (opName.equals("JE")) {
            if (comp.zero == 1) {
                int[] newPc = BitUtils.intToBits8(operand);
                Object[] pcUpdate = CpuComponents.dFlipFlop8BitUpdate(newPc, simClock, comp.pcStates);
                comp.pc = (int[]) pcUpdate[0];
                comp.pcStates = (List<Map<String, Integer>>) pcUpdate[2];
            }
        } else if (opName.equals("JNE")) {
            if (comp.zero == 0) {
                int[] newPc = BitUtils.intToBits8(operand);
                Object[] pcUpdate = CpuComponents.dFlipFlop8BitUpdate(newPc, simClock, comp.pcStates);
                comp.pc = (int[]) pcUpdate[0];
                comp.pcStates = (List<Map<String, Integer>>) pcUpdate[2];
            }
        } else if (opName.equals("OUT")) {
            comp.bus = Arrays.copyOf(comp.aReg, comp.aReg.length);
            Object[] outUpdate = CpuComponents.dFlipFlop8BitUpdate(comp.bus, simClock, comp.outStates);
            comp.outReg = (int[]) outUpdate[0];
            comp.outStates = (List<Map<String, Integer>>) outUpdate[2];
            System.out.println("OUT executed: out_reg=" + BitUtils.bitsToInt(comp.outReg));
        } else if (opName.equals("JMP")) {
            int[] newPc = BitUtils.intToBits8(operand);
            Object[] pcUpdate = CpuComponents.dFlipFlop8BitUpdate(newPc, simClock, comp.pcStates);
            comp.pc = (int[]) pcUpdate[0];
            comp.pcStates = (List<Map<String, Integer>>) pcUpdate[2];
        } else if (opName.equals("HLT")) {
            halted = true;
            System.out.println("CPU Halted");
        }
    }

    public Memory getMemory() {
        return memory;
    }

    public CpuComponents getComp() {
        return comp;
    }
}