package memory;

public class Memory {
    private final Object[] memory;
    private final int size = 40;

    public Memory() {
        memory = new Object[size];
    }

    public int getSize() {
        return size;
    }

    public Object read(int index) {
        checkBounds(index);
        return memory[index];
    }

    public void write(int index, Object value) {
        checkBounds(index);
        memory[index] = value;
    }

    public void clear(int start, int end) {
        for (int i = start; i <= end; i++) {
            memory[i] = null;
        }
    }

    private void checkBounds(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Memory access out of bounds at index " + index);
        }
    }

    public void printMemory() {
        System.out.println("------ MEMORY ------");
        for (int i = 0; i < size; i++) {
            System.out.println(i + ": " + memory[i]);
        }
        System.out.println("--------------------");
    }
}