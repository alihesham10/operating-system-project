package mutex;

import model.OSProcess;

import java.util.LinkedList;
import java.util.Queue;

public class Mutex {
    private final String resourceName;
    private OSProcess owner;
    private final Queue<OSProcess> waitingQueue;

    public Mutex(String resourceName) {
        this.resourceName = resourceName;
        this.owner = null;
        this.waitingQueue = new LinkedList<>();
    }

    public String getResourceName() {
        return resourceName;
    }

    public OSProcess getOwner() {
        return owner;
    }

    public boolean isFree() {
        return owner == null;
    }

    public Queue<OSProcess> getWaitingQueue() {
        return waitingQueue;
    }

    public boolean isOwnedBy(OSProcess process) {
        return owner != null && owner == process;
    }

    public boolean acquire(OSProcess process) {
        if (isOwnedBy(process)) {
            return true;
        }

        if (isFree()) {
            owner = process;
            return true;
        }

        if (!waitingQueue.contains(process)) {
            waitingQueue.add(process);
        }

        return false;
    }

    public OSProcess release(OSProcess process) {
        if (!isOwnedBy(process)) {
            throw new IllegalStateException(
                    "Process " + process.getPcb().getProcessId() +
                    " cannot release mutex " + resourceName +
                    " because it is not the owner."
            );
        }

        owner = null;

        if (!waitingQueue.isEmpty()) {
            OSProcess nextProcess = waitingQueue.poll();
            owner = nextProcess;
            return nextProcess;
        }

        return null;
    }

    @Override
    public String toString() {
        String ownerId = (owner == null) ? "none" : String.valueOf(owner.getPcb().getProcessId());

        StringBuilder waitingIds = new StringBuilder("[");
        boolean first = true;
        for (OSProcess process : waitingQueue) {
            if (!first) {
                waitingIds.append(", ");
            }
            waitingIds.append(process.getPcb().getProcessId());
            first = false;
        }
        waitingIds.append("]");

        return "Mutex{" +
                "resourceName='" + resourceName + '\'' +
                ", owner=" + ownerId +
                ", waitingQueue=" + waitingIds +
                '}';
    }
}