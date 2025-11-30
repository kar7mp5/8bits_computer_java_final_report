import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CpuComponents {
    public int[] aReg = new int[8];
    public int[] bReg = new int[8];
    public int[] pc = new int[8];
    public int[] ir = new int[8];
    public int[] mar = new int[8];
    public int[] outReg = new int[8];
    public int[] bus = new int[8];
    public int zero = 0;
    public int carry = 0;
    public int greater = 0;
    public int less = 0;
    public List<Map<String, Integer>> aStates = new ArrayList<>();
    public List<Map<String, Integer>> bStates = new ArrayList<>();
    public List<Map<String, Integer>> outStates = new ArrayList<>();
    public List<Map<String, Integer>> pcStates = new ArrayList<>();
    public List<Map<String, Integer>> marStates = new ArrayList<>();
    public List<Map<String, Integer>> irStates = new ArrayList<>();

    public CpuComponents() {
        for (int i = 0; i < 8; i++) {
            aStates.add(new HashMap<>());
            bStates.add(new HashMap<>());
            outStates.add(new HashMap<>());
            pcStates.add(new HashMap<>());
            marStates.add(new HashMap<>());
            irStates.add(new HashMap<>());
        }
    }

    public static Object[] dFlipFlop8BitUpdate(int[] dBits, int clock, List<Map<String, Integer>> states) {
        int[] qBits = new int[8];
        int[] qBarBits = new int[8];
        for (int i = 0; i < 8; i++) {
            int prevClock = states.get(i).getOrDefault("prev_clock", 0);
            int q = states.get(i).getOrDefault("Q", 0);
            int risingEdge = (clock == 1 && prevClock == 0) ? 1 : 0;
            if (risingEdge == 1) {
                states.get(i).put("Q", dBits[i]);
            }
            states.get(i).put("prev_clock", clock);
            qBits[i] = states.get(i).get("Q");
            qBarBits[i] = utils.GateUtils.notGate(states.get(i).get("Q"));
        }
        return new Object[]{qBits, qBarBits, states};
    }
}