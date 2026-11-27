package main;

import loader.ProgramLoader;
import model.OSProcess;

public class TestLoaderMain {
    public static void main(String[] args) {
        try {
            OSProcess process1 = new OSProcess(1, 0, "Program1", "programs/program1.txt");

            ProgramLoader loader = new ProgramLoader();
            loader.loadProgram(process1);

            System.out.println("Loaded instructions for process 1:");
            for (String instruction : process1.getInstructions()) {
                System.out.println(instruction);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}