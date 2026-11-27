package loader;

import model.OSProcess;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ProgramLoader {

    public void loadProgram(OSProcess process) throws IOException {
        List<String> instructions = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(process.getSourceFilePath()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (!line.isEmpty()) {
                    instructions.add(line);
                }
            }
        }

        process.setInstructions(instructions);
    }
}