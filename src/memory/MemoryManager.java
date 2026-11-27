package memory;

import model.OSProcess;
import model.Variable;

import java.util.List;

public class MemoryManager {

    private final Memory memory;
    private int nextFreeIndex;

    public MemoryManager() {
        memory = new Memory();
        nextFreeIndex = 0;
    }

    public Memory getMemory() {
        return memory;
    }


    public void loadProcess(OSProcess process) {

        List<String> instructions = process.getInstructions();
        List<Variable> variables = process.getVariables();

        int requiredSize = 1 + instructions.size() + 3;

        if (nextFreeIndex + requiredSize > memory.getSize()) {
            throw new RuntimeException("Not enough memory to load process " + process.getPcb().getProcessId());
        }

        int start = nextFreeIndex;
        memory.write(nextFreeIndex++, process.getPcb());
        for (String instr : instructions) {
            memory.write(nextFreeIndex++, instr);
        }
        for (int i = 0; i < 3; i++) {
            if (i < variables.size()) {
                memory.write(nextFreeIndex++, variables.get(i));
            } else {
                memory.write(nextFreeIndex++, null);
            }
        }

        int end = nextFreeIndex - 1;

        process.getPcb().setMemoryStart(start);
        process.getPcb().setMemoryEnd(end);
        process.setInMemory(true);
    }

    
    public Object read(OSProcess process, int index) {
        checkProcessBounds(process, index);
        return memory.read(index);
    }

    public void write(OSProcess process, int index, Object value) {
        checkProcessBounds(process, index);
        memory.write(index, value);
    }

    private void checkProcessBounds(OSProcess process, int index) {
        int start = process.getPcb().getMemoryStart();
        int end = process.getPcb().getMemoryEnd();

        if (index < start || index > end) {
            throw new RuntimeException(
                    "Process " + process.getPcb().getProcessId() +
                    " tried to access memory,out of bounds!"
            );
        }
    }

    
    public void removeProcess(OSProcess process) {
        int start = process.getPcb().getMemoryStart();
        int end = process.getPcb().getMemoryEnd();

        memory.clear(start, end);

        process.setInMemory(false);
    }
}