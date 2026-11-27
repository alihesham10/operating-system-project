package main;

import interpreter.Interpreter;
import loader.ProgramLoader;
import memory.MemoryManager;
import model.OSProcess;
import model.ProcessState;
import mutex.MutexManager;
import systemcalls.SystemCalls;

public class TestInterpreterMain {

    public static void main(String[] args) {

        try {

            // 🔴 Create process
            OSProcess process = new OSProcess(1, 0, "Program1", "programs/program1.txt");

            // 🔴 Load program (instructions into process object)
            ProgramLoader loader = new ProgramLoader();
            loader.loadProgram(process);

            // 🔴 Create MemoryManager
            MemoryManager memoryManager = new MemoryManager();

            // 🔴 Load process INTO MEMORY
            memoryManager.loadProcess(process);

            // 🔴 Create SystemCalls WITH memory
            SystemCalls systemCalls = new SystemCalls(memoryManager);

            // 🔴 Mutex
            MutexManager mutexManager = new MutexManager();

            // 🔴 Interpreter WITH memory
            Interpreter interpreter =
                    new Interpreter(systemCalls, mutexManager, memoryManager);

            process.setProcessState(ProcessState.READY);

            // 🔴 Execution loop
            while (!process.isFinished() &&
                   process.getProcessState() != ProcessState.BLOCKED) {

                process.setProcessState(ProcessState.RUNNING);

                // ❌ REMOVED: getCurrentInstruction()
                // ✅ Interpreter now prints instruction itself

                interpreter.executeCurrentInstruction(process);

                if (!process.isFinished() &&
                    process.getProcessState() != ProcessState.BLOCKED) {

                    process.setProcessState(ProcessState.READY);
                }
            }

            // 🔴 Final state
            if (process.getProcessState() == ProcessState.BLOCKED) {
                System.out.println("Process is blocked.");
            } else {
                System.out.println("Process finished.");
            }

            System.out.println(process);
            System.out.println(memoryManager.getMemory()); // optional debug
            System.out.println(mutexManager);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}