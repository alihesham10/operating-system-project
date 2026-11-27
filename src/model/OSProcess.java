package model;

import java.util.ArrayList;
import java.util.List;

public class OSProcess {
    private PCB pcb;
    private int arrivalTime;
    private String programName;
    private String sourceFilePath;
    private List<String> instructions;
    private List<Variable> variables;
    private boolean inMemory;

    public OSProcess(int processId, int arrivalTime, String programName, String sourceFilePath) {
        this.pcb = new PCB(processId, ProcessState.NEW, 0, -1, -1);
        this.arrivalTime = arrivalTime;
        this.programName = programName;
        this.sourceFilePath = sourceFilePath;
        this.instructions = new ArrayList<>();
        this.variables = new ArrayList<>();
        this.inMemory = false;
    }

    public PCB getPcb() {
        return pcb;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public String getProgramName() {
        return programName;
    }

    public String getSourceFilePath() {
        return sourceFilePath;
    }

    public List<String> getInstructions() {
        return instructions;
    }

    public void setInstructions(List<String> instructions) {
        if (instructions == null) {
            this.instructions = new ArrayList<>();
        } else {
            this.instructions = new ArrayList<>(instructions);
        }
    }

    public List<Variable> getVariables() {
        return variables;
    }

    public void setInMemory(boolean inMemory) {
        this.inMemory = inMemory;
    }

    public boolean isInMemory() {
        return inMemory;
    }

    public ProcessState getProcessState() {
        return pcb.getProcessState();
    }

    public void setProcessState(ProcessState state) {
        pcb.setProcessState(state);
    }

    public int getProgramCounter() {
        return pcb.getProgramCounter();
    }

    public void setProgramCounter(int pc) {
        pcb.setProgramCounter(pc);
    }

    public void resetProgramCounter() {
        pcb.setProgramCounter(0);
    }

    public String getCurrentInstruction() {
        int pc = pcb.getProgramCounter();
        if (pc >= 0 && pc < instructions.size()) {
            return instructions.get(pc);
        }
        return null;
    }

    public void incrementPC() {
        pcb.setProgramCounter(pcb.getProgramCounter() + 1);
    }

    public boolean isFinished() {
        return pcb.getProgramCounter() >= instructions.size();
    }

    public boolean hasVariable(String name) {
        return getVariableValue(name) != null;
    }

    public void setVariable(String name, String value) {
        for (Variable variable : variables) {
            if (variable.getName().equals(name)) {
                variable.setValue(value);
                return;
            }
        }

        if (variables.size() < 3) {
            variables.add(new Variable(name, value));
        } else {
            throw new IllegalStateException(
                    "Process " + pcb.getProcessId() + " cannot store more than 3 variables."
            );
        }
    }

    public String getVariableValue(String name) {
        for (Variable variable : variables) {
            if (variable.getName().equals(name)) {
                return variable.getValue();
            }
        }
        return null;
    }
    
    

    @Override
    public String toString() {
        return "OSProcess{" +
                "pcb=" + pcb +
                ", arrivalTime=" + arrivalTime +
                ", programName='" + programName + '\'' +
                ", sourceFilePath='" + sourceFilePath + '\'' +
                ", instructions=" + instructions +
                ", variables=" + variables +
                ", inMemory=" + inMemory +
                '}';
    }
}