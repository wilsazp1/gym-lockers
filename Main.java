import java.util.Scanner;
public class Main {

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        LockerRoom room = readLockers(in);
        if (room == null) {
            return;
        }
        System.out.println(room.status());

        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            execute(room, line.split("\\s+"));
        }
    }

    private static LockerRoom readLockers(Scanner in) {
        try {
            if (!in.hasNext()) {
                throw new IllegalArgumentException("the number of lockers is missing");
            }
            int n = parseInt(in.next(), "the number of lockers");
            LockerRoom room = new LockerRoom(n);
            for (int i = 0; i < n; i++) {
                if (!in.hasNext()) {
                    throw new IllegalArgumentException("expected " + n + " locker sizes");
                }
                room.addLocker(parseInt(in.next(), "a locker size"));
            }
            return room;
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    private static void execute(LockerRoom room, String[] words) {
        try {
            String command = words[0];
            if (command.equals("put")) {
                checkWords(words, 3, "put <name> <bagSize>");
                doPut(room, words[1], parseInt(words[2], "a bag size"));
            } else if (command.equals("take")) {
                checkWords(words, 2, "take <name>");
                doTake(room, words[1]);
            } else if (command.equals("where")) {
                checkWords(words, 2, "where <name>");
                Locker locker = room.findByName(words[1]);
                if (locker == null) {
                    throw new IllegalStateException(words[1] + " has no locker");
                }
                System.out.println(words[1] + ": locker " + locker.getNumber());
            } else if (command.equals("status")) {
                checkWords(words, 1, "status");
                System.out.println(room.status());
            } else if (command.equals("report")) {
                checkWords(words, 1, "report");
                System.out.println(room.report());
            } else if (command.equals("day")) {
                checkWords(words, 2, "day <barcode>");
                runDay(words[1]);
            } else {
                throw new IllegalArgumentException("unknown command: " + command);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void doPut(LockerRoom room, String name, int bagSize) {
        try {
            Student student = new Student(name, bagSize);
            Locker locker = room.put(student);
            System.out.println(name + " -> locker " + locker.getNumber()
                    + " (" + locker.getSize() + " l)");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void doTake(LockerRoom room, String name) {
        try {
            Locker locker = room.take(name);
            System.out.println(name + " took the bag from locker " + locker.getNumber());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void runDay(String barcode) {
        if (barcode.length() != 6) {
            throw new IllegalArgumentException("a barcode must have 6 digits");
        }
        for (int i = 0; i < barcode.length(); i++) {
            char c = barcode.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException("a barcode must have 6 digits");
            }
        }

        int[] sizes = {10, 20, 20, 30, 50, 80};
        LockerRoom room = new LockerRoom(sizes.length);
        for (int i = 0; i < sizes.length; i++) {
            room.addLocker(sizes[i]);
        }

        for (int i = 0; i < 6; i++) {
            int digit = barcode.charAt(i) - '0';
            doPut(room, "S" + (i + 1), (digit + 1) * 5);
        }
        doTake(room, "S2");
        doTake(room, "S5");
        doPut(room, "S7", 40);
        doPut(room, "S8", 15);
        System.out.println(room.report());
    }

    private static void checkWords(String[] words, int expected, String usage) {
        if (words.length != expected) {
            throw new IllegalArgumentException("usage: " + usage);
        }
    }

    private static int parseInt(String text, String what) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " must be a whole number");
        }
    }
}
