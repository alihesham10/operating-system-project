package main;

import model.OSProcess;
import model.ProcessState;
import mutex.MutexManager;

public class TestMutexMain {
    public static void main(String[] args) {
        try {
            MutexManager mutexManager = new MutexManager();

            OSProcess process1 = new OSProcess(1, 0, "Program1", "programs/program1.txt");
            OSProcess process2 = new OSProcess(2, 1, "Program2", "programs/program2.txt");

            process1.setProcessState(ProcessState.READY);
            process2.setProcessState(ProcessState.READY);

            System.out.println("=== Initial State ===");
            System.out.println(process1);
            System.out.println(process2);
            System.out.println(mutexManager);
            System.out.println();

            System.out.println("=== Process 1 tries semWait(file) ===");
            boolean p1Acquired = mutexManager.semWait(process1, "file");
            System.out.println("Process 1 acquired file? " + p1Acquired);
            System.out.println("Process 1 state: " + process1.getProcessState());
            System.out.println("Process 2 state: " + process2.getProcessState());
            System.out.println(mutexManager);
            System.out.println();

            System.out.println("=== Process 2 tries semWait(file) ===");
            boolean p2Acquired = mutexManager.semWait(process2, "file");
            System.out.println("Process 2 acquired file? " + p2Acquired);
            System.out.println("Process 1 state: " + process1.getProcessState());
            System.out.println("Process 2 state: " + process2.getProcessState());
            System.out.println("Is Process 2 blocked? " + mutexManager.isProcessBlocked(process2));
            System.out.println(mutexManager);
            System.out.println();

            System.out.println("=== Process 1 does semSignal(file) ===");
            OSProcess unblockedProcess = mutexManager.semSignal(process1, "file");
            System.out.println("Unblocked process: " +
                    (unblockedProcess == null ? "none" : unblockedProcess.getPcb().getProcessId()));
            System.out.println("Process 1 state: " + process1.getProcessState());
            System.out.println("Process 2 state: " + process2.getProcessState());
            System.out.println("Is Process 2 blocked? " + mutexManager.isProcessBlocked(process2));
            System.out.println(mutexManager);
            System.out.println();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}