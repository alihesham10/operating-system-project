package systemcalls;

import memory.MemoryManager;
import model.OSProcess;
import model.Variable;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class SystemCalls {

    private final Scanner scanner;
    private final MemoryManager memoryManager;

    public SystemCalls(MemoryManager memoryManager) {
        this.scanner = new Scanner(System.in);
        this.memoryManager = memoryManager;
    }

    // =========================
    // INPUT / OUTPUT
    // =========================

    public String takeInput() {
        System.out.println("Please enter a value");
        return scanner.nextLine();
    }

    public void printOnScreen(String data) {
        System.out.println(data);
    }

    // =========================
    // FILE SYSTEM
    // =========================

    public String readFile(String fileName) throws IOException {
        StringBuilder content = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (!firstLine) {
                    content.append(System.lineSeparator());
                }
                content.append(line);
                firstLine = false;
            }
        }

        return content.toString();
    }

    public void writeFile(String fileName, String data) throws IOException {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(data);
        }
    }

    // =========================
    // VARIABLE HANDLING (MEMORY-BASED)
    // =========================

    private int findVariableIndex(OSProcess process, String name) {

        int start = process.getPcb().getMemoryStart();
        int end = process.getPcb().getMemoryEnd();

        for (int i = start; i <= end; i++) {
            Object obj = memoryManager.read(process, i);

            if (obj instanceof Variable) {
                Variable var = (Variable) obj;
                if (var.getName().equals(name)) {
                    return i;
                }
            }
        }

        return -1;
    }

    public String readVariable(OSProcess process, String variableName) {

        int index = findVariableIndex(process, variableName);

        if (index == -1) {
            throw new RuntimeException("Variable " + variableName + " not found");
        }

        Variable var = (Variable) memoryManager.read(process, index);
        return var.getValue();
    }

    public void writeVariable(OSProcess process, String variableName, String value) {

        int index = findVariableIndex(process, variableName);


        if (index != -1) {
            memoryManager.write(process, index, new Variable(variableName, value));
            return;
        }

        int start = process.getPcb().getMemoryStart();
        int end = process.getPcb().getMemoryEnd();

        for (int i = start; i <= end; i++) {
            Object obj = memoryManager.read(process, i);

            if (obj == null) {
                memoryManager.write(process, i, new Variable(variableName, value));
                return;
            }
        }

        throw new RuntimeException("No space available for new variable in process memory");
    }
}