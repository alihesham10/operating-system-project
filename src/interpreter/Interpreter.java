package interpreter;

import memory.MemoryManager;
import model.OSProcess;
import model.ProcessState;
import mutex.MutexManager;
import systemcalls.SystemCalls;

import java.io.IOException;

public class Interpreter {

    private final SystemCalls systemCalls;
    private final MutexManager mutexManager;
    private final MemoryManager memoryManager;

    public Interpreter(SystemCalls systemCalls, MutexManager mutexManager, MemoryManager memoryManager) {
        this.systemCalls = systemCalls;
        this.mutexManager = mutexManager;
        this.memoryManager = memoryManager;
    }

    public void executeCurrentInstruction(OSProcess process) throws IOException {

        int pc = process.getPcb().getProgramCounter();

        // 🔴 Fetch instruction FROM MEMORY (NOT from list)
        int memIndex = process.getPcb().getMemoryStart() + 1 + pc;
        Object obj = memoryManager.read(process, memIndex);

        if (obj == null) {
            process.setProcessState(ProcessState.FINISHED);
            return;
        }

        String instruction = (String) obj;

        System.out.println("Executing: " + instruction);

        String[] parts = instruction.trim().split("\\s+");
        String command = parts[0];

        switch (command) {

            case "assign":
                executeAssign(process, parts);
                process.incrementPC();
                break;

            case "print":
                executePrint(process, parts);
                process.incrementPC();
                break;

            case "printFromTo":
                executePrintFromTo(process, parts);
                process.incrementPC();
                break;

            case "writeFile":
                executeWriteFile(process, parts);
                process.incrementPC();
                break;

            case "semWait":
                executeSemWait(process, parts);
                break;

            case "semSignal":
                executeSemSignal(process, parts);
                process.incrementPC();
                break;

            default:
                throw new IllegalArgumentException("Unknown instruction: " + instruction);
        }

        if (process.isFinished()) {
            process.setProcessState(ProcessState.FINISHED);
        }
    }

    private void executeAssign(OSProcess process, String[] parts) throws IOException {

        String variableName = parts[1];

        if (parts.length == 3 && "input".equals(parts[2])) {
            String inputValue = systemCalls.takeInput();
            systemCalls.writeVariable(process, variableName, inputValue);
            return;
        }

        if (parts.length == 4 && "readFile".equals(parts[2])) {
            String fileNameVariable = parts[3];
            String fileName = systemCalls.readVariable(process, fileNameVariable);

            String fileContent = systemCalls.readFile(fileName);
            systemCalls.writeVariable(process, variableName, fileContent);
            return;
        }

        StringBuilder value = new StringBuilder();
        for (int i = 2; i < parts.length; i++) {
            if (i > 2) value.append(" ");
            value.append(parts[i]);
        }

        systemCalls.writeVariable(process, variableName, value.toString());
    }

    private void executePrint(OSProcess process, String[] parts) {
        String value = systemCalls.readVariable(process, parts[1]);
        systemCalls.printOnScreen(value);
    }

    private void executePrintFromTo(OSProcess process, String[] parts) {

        int x = Integer.parseInt(systemCalls.readVariable(process, parts[1]));
        int y = Integer.parseInt(systemCalls.readVariable(process, parts[2]));

        int start = Math.min(x, y);
        int end = Math.max(x, y);

        StringBuilder result = new StringBuilder();

        for (int i = start + 1; i < end; i++) {
            if (result.length() > 0) result.append(" ");
            result.append(i);
        }

        systemCalls.printOnScreen(result.toString());
    }

    private void executeWriteFile(OSProcess process, String[] parts) throws IOException {

        String fileName = systemCalls.readVariable(process, parts[1]);
        String data = systemCalls.readVariable(process, parts[2]);

        systemCalls.writeFile(fileName, data);
    }

    private void executeSemWait(OSProcess process, String[] parts) {

        boolean acquired = mutexManager.semWait(process, parts[1]);

        if (acquired) {
            process.incrementPC();
        }
    }

    private void executeSemSignal(OSProcess process, String[] parts) {
        mutexManager.semSignal(process, parts[1]);
    }
}