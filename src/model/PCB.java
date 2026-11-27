package model;

public class PCB {
    private int processId;
    private ProcessState processState;
    private int programCounter;
    private int memoryStart;
    private int memoryEnd;

    public PCB(int processId, ProcessState processState, int programCounter, int memoryStart, int memoryEnd) {
        this.processId = processId;
        this.processState = processState;
        this.programCounter = programCounter;
        this.memoryStart = memoryStart;
        this.memoryEnd = memoryEnd;
    }

    public int getProcessId() {
        return processId;
    }

    public void setProcessId(int processId) {
        this.processId = processId;
    }

    public ProcessState getProcessState() {
        return processState;
    }

    public void setProcessState(ProcessState processState) {
        this.processState = processState;
    }

    public int getProgramCounter() {
        return programCounter;
    }

    public void setProgramCounter(int programCounter) {
        this.programCounter = programCounter;
    }

    public int getMemoryStart() {
        return memoryStart;
    }

    public void setMemoryStart(int memoryStart) {
        this.memoryStart = memoryStart;
    }

    public int getMemoryEnd() {
        return memoryEnd;
    }

    public void setMemoryEnd(int memoryEnd) {
        this.memoryEnd = memoryEnd;
    }

    @Override
    public String toString() {
        return "PCB{" +
                "processId=" + processId +
                ", processState=" + processState +
                ", programCounter=" + programCounter +
                ", memoryStart=" + memoryStart +
                ", memoryEnd=" + memoryEnd +
                '}';
    }
}
