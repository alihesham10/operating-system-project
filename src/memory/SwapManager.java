package memory;

import model.OSProcess;
import model.Variable;
import java.io.*;

public class SwapManager {

    private static final String SWAP_FOLDER = "swap/";

    public SwapManager() {
        File folder = new File(SWAP_FOLDER);
        if (!folder.exists()) {
            folder.mkdir();
        }
    }

    public void swapOut(OSProcess process) {
        String fileName = SWAP_FOLDER + "process_" + process.getPcb().getProcessId() + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {

            // Write PCB info
            writer.write("PID:" + process.getPcb().getProcessId());
            writer.newLine();
            writer.write("PC:" + process.getPcb().getProgramCounter());
            writer.newLine();

            // Write instructions
            writer.write("INSTRUCTIONS");
            writer.newLine();
            for (String instr : process.getInstructions()) {
                writer.write(instr);
                writer.newLine();
            }

            // Write variables
            writer.write("VARIABLES");
            writer.newLine();
            for (Variable var : process.getVariables()) {
                writer.write(var.getName() + "=" + var.getValue());
                writer.newLine();
            }

            process.setInMemory(false);
            process.getPcb().setMemoryStart(-1);
            process.getPcb().setMemoryEnd(-1);

            System.out.println("Process " + process.getPcb().getProcessId() + " swapped OUT to disk.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void swapIn(OSProcess process) {
        String fileName = SWAP_FOLDER + "process_" + process.getPcb().getProcessId() + ".txt";

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {

            process.getInstructions().clear();
            process.getVariables().clear();

            String line;

            // Read PCB info
            line = reader.readLine(); // PID
            line = reader.readLine(); // PC
            int pc = Integer.parseInt(line.split(":")[1]);
            process.getPcb().setProgramCounter(pc);

            // Read instructions
            reader.readLine(); // "INSTRUCTIONS"
            while ((line = reader.readLine()) != null && !line.equals("VARIABLES")) {
                process.getInstructions().add(line);
            }

            // Read variables
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("=");
                process.getVariables().add(new Variable(parts[0], parts[1]));
            }

            process.setInMemory(true);

            System.out.println("Process " + process.getPcb().getProcessId() + " swapped IN from disk.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}