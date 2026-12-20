public class Locker {
    private int number;
    private int size;
    private Student owner;

    public Locker(int number, int size) {
        if (number < 1) {
            throw new IllegalArgumentException("a locker number must be positive");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("a locker size must be 1-100");
        }
        this.number = number;
        this.size = size;
    }

    public int getNumber() {
        return number;
    }

    public int getSize() {
        return size;
    }

    public Student getOwner() {
        return owner;
    }

    public boolean isFree() {
        return owner == null;
    }

    public void put(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("a student must not be null");
        }
        if (!isFree()) {
            throw new IllegalStateException("locker " + number + " is occupied");
        }
        if (student.getBagSize() > size) {
            throw new IllegalArgumentException("the bag does not fit into locker " + number);
        }
        owner = student;
    }

    public Student take() {
        if (isFree()) {
            throw new IllegalStateException("locker " + number + " is empty");
        }
        Student student = owner;
        owner = null;
        return student;
    }

    public int getEmptySpace() {
        if (isFree()) {
            return size;
        }
        return size - owner.getBagSize();
    }

    @Override
    public String toString() {
        String text = "Locker " + number + " (" + size + " l): ";
        if (isFree()) {
            return text + "free";
        }
        return text + owner.getName() + ", bag " + owner.getBagSize() + " l";
    }

    public String toReportString() {
        if (isFree()) {
            return toString();
        }
        return toString() + ", empty " + getEmptySpace() + " l";
    }
}
