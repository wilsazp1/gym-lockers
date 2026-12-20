public class Student {
    private String name;
    private int bagSize;

    public Student(String name, int bagSize) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("a name must not be empty");
        }
        this.name = name.trim();
        setBagSize(bagSize);
    }

    public String getName() {
        return name;
    }

    public int getBagSize() {
        return bagSize;
    }

    public void setBagSize(int size) {
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("a bag must have 1-100 l");
        }
        this.bagSize = size;
    }
}
