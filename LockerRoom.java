
public class LockerRoom {
    private Locker[] lockers;
    private int count;

    public LockerRoom(int capacity) {
        if (capacity < 1 || capacity > 1000) {
            throw new IllegalArgumentException("the number of lockers must be 1-1000");
        }
        lockers = new Locker[capacity];
        count = 0;
    }

    public int getCount() {
        return count;
    }

    public void addLocker(int size) {
        if (count == lockers.length) {
            throw new IllegalStateException("the locker room is full");
        }
        lockers[count] = new Locker(count + 1, size);
        count++;
    }

    public Locker findByName(String name) {
        for (int i = 0; i < count; i++) {
            Locker locker = lockers[i];
            if (!locker.isFree() && locker.getOwner().getName().equals(name)) {
                return locker;
            }
        }
        return null;
    }

    public Locker put(Student student) {
        if (findByName(student.getName()) != null) {
            throw new IllegalStateException(student.getName() + " already has a locker");
        }
        Locker best = null;
        for (int i = 0; i < count; i++) {
            Locker locker = lockers[i];
            if (locker.isFree() && locker.getSize() >= student.getBagSize()) {
                if (best == null || locker.getSize() < best.getSize()) {
                    best = locker;
                }
            }
        }
        if (best == null) {
            throw new IllegalStateException("no free locker for " + student.getName());
        }
        best.put(student);
        return best;
    }

    public Locker take(String name) {
        Locker locker = findByName(name);
        if (locker == null) {
            throw new IllegalStateException(name + " has no locker");
        }
        locker.take();
        return locker;
    }

    public String status() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append("\n");
            }
            sb.append(lockers[i].toString());
        }
        return sb.toString();
    }

    public String report() {
        StringBuilder sb = new StringBuilder();
        int occupied = 0;
        int freeVolume = 0;
        int occupiedVolume = 0;
        int bagsVolume = 0;
        for (int i = 0; i < count; i++) {
            Locker locker = lockers[i];
            sb.append(locker.toReportString()).append("\n");
            if (locker.isFree()) {
                freeVolume += locker.getSize();
            } else {
                occupied++;
                occupiedVolume += locker.getSize();
                bagsVolume += locker.getOwner().getBagSize();
            }
        }
        sb.append("Occupied lockers: ").append(occupied).append(" of ").append(count).append("\n");
        sb.append("Free volume: ").append(freeVolume).append(" l\n");
        sb.append("Occupied volume: ").append(occupiedVolume).append(" l (bags ")
          .append(bagsVolume).append(" l, empty ").append(occupiedVolume - bagsVolume).append(" l)");
        return sb.toString();
    }
}
