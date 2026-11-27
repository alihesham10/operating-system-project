package mutex;

import model.OSProcess;
import model.ProcessState;

import java.util.LinkedList;
import java.util.Queue;

public class MutexManager {
    private final Mutex userInputMutex;
    private final Mutex userOutputMutex;
    private final Mutex fileMutex;
    private final Queue<OSProcess> generalBlockedQueue;

    public MutexManager() {
        this.userInputMutex = new Mutex("userInput");
        this.userOutputMutex = new Mutex("userOutput");
        this.fileMutex = new Mutex("file");
        this.generalBlockedQueue = new LinkedList<>();
    }

    public Mutex getUserInputMutex() {
        return userInputMutex;
    }

    public Mutex getUserOutputMutex() {
        return userOutputMutex;
    }

    public Mutex getFileMutex() {
        return fileMutex;
    }

    public Queue<OSProcess> getGeneralBlockedQueue() {
        return generalBlockedQueue;
    }

    public boolean semWait(OSProcess process, String resourceName) {
        Mutex mutex = getMutexByName(resourceName);

        boolean acquired = mutex.acquire(process);

        if (acquired) {
            return true;
        }

        if (!generalBlockedQueue.contains(process)) {
            generalBlockedQueue.add(process);
        }

        process.setProcessState(ProcessState.BLOCKED);
        return false;
    }

    public OSProcess semSignal(OSProcess process, String resourceName) {
        Mutex mutex = getMutexByName(resourceName);

        OSProcess unblockedProcess = mutex.release(process);

        if (unblockedProcess != null) {
            generalBlockedQueue.remove(unblockedProcess);
            unblockedProcess.setProcessState(ProcessState.READY);
        }

        return unblockedProcess;
    }

    public boolean isProcessBlocked(OSProcess process) {
        return generalBlockedQueue.contains(process);
    }

    public Queue<OSProcess> getResourceWaitingQueue(String resourceName) {
        return getMutexByName(resourceName).getWaitingQueue();
    }

    private Mutex getMutexByName(String resourceName) {
        switch (resourceName) {
            case "userInput":
                return userInputMutex;
            case "userOutput":
                return userOutputMutex;
            case "file":
                return fileMutex;
            default:
                throw new IllegalArgumentException("Unknown resource name: " + resourceName);
        }
    }

    @Override
    public String toString() {
        return "MutexManager{" +
                "userInputMutex=" + userInputMutex +
                ", userOutputMutex=" + userOutputMutex +
                ", fileMutex=" + fileMutex +
                ", generalBlockedQueueSize=" + generalBlockedQueue.size() +
                '}';
    }
}
