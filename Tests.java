import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Tests {
    private static final String SETUP = "6\n10 20 20 30 50 80\n";
    private static final String SETUP_OUTPUT =
            "Locker 1 (10 l): free\nLocker 2 (20 l): free\nLocker 3 (20 l): free\n"
            + "Locker 4 (30 l): free\nLocker 5 (50 l): free\nLocker 6 (80 l): free\n";

    private static int number = 0;
    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        // normal cases
        test("put Aliya 15", "Aliya -> locker 2 (20 l)");
        test("put Aliya 25\nput Dias 18\nput Erlan 18",
                "Aliya -> locker 4 (30 l)\nDias -> locker 2 (20 l)\nErlan -> locker 3 (20 l)");
        test("put Aliya 15\ntake Aliya",
                "Aliya -> locker 2 (20 l)\nAliya took the bag from locker 2");
        test("put Aliya 15\nwhere Aliya", "Aliya -> locker 2 (20 l)\nAliya: locker 2");

        // edge cases
        test("put Aliya 20", "Aliya -> locker 2 (20 l)");
        test("put Aliya 1", "Aliya -> locker 1 (10 l)");
        test("put Aliya 80", "Aliya -> locker 6 (80 l)");
        test("put Aliya 20\nput Dias 20\nput Erlan 20",
                "Aliya -> locker 2 (20 l)\nDias -> locker 3 (20 l)\nErlan -> locker 4 (30 l)");
        test("put Aliya 100", "Error: no free locker for Aliya");


        test("put Erlan 120", "Error: a bag must have 1-100 l");
        test("put Erlan 0", "Error: a bag must have 1-100 l");
        test("put Erlan abc", "Error: a bag size must be a whole number");
        test("put Aliya 15\nput Aliya 5", "Aliya -> locker 2 (20 l)\nError: Aliya already has a locker");
        test("take Bob", "Error: Bob has no locker");
        test("where Bob", "Error: Bob has no locker");
        test("put Aliya", "Error: usage: put <name> <bagSize>");
        test("dance", "Error: unknown command: dance");

        test("put Aliya 15\nput Dias 25\nput Erlan 18\nreport",
                "Aliya -> locker 2 (20 l)\nDias -> locker 4 (30 l)\nErlan -> locker 3 (20 l)\n"
                + "Locker 1 (10 l): free\n"
                + "Locker 2 (20 l): Aliya, bag 15 l, empty 5 l\n"
                + "Locker 3 (20 l): Erlan, bag 18 l, empty 2 l\n"
                + "Locker 4 (30 l): Dias, bag 25 l, empty 5 l\n"
                + "Locker 5 (50 l): free\n"
                + "Locker 6 (80 l): free\n"
                + "Occupied lockers: 3 of 6\n"
                + "Free volume: 140 l\n"
                + "Occupied volume: 70 l (bags 58 l, empty 12 l)");

        String day = "S1 -> locker 2 (20 l)\nS2 -> locker 3 (20 l)\nS3 -> locker 1 (10 l)\n"
                + "S4 -> locker 5 (50 l)\nS5 -> locker 6 (80 l)\nError: no free locker for S6\n"
                + "S2 took the bag from locker 3\nS5 took the bag from locker 6\n"
                + "S7 -> locker 6 (80 l)\nS8 -> locker 3 (20 l)\n"
                + "Locker 1 (10 l): S3, bag 5 l, empty 5 l\n"
                + "Locker 2 (20 l): S1, bag 15 l, empty 5 l\n"
                + "Locker 3 (20 l): S8, bag 15 l, empty 5 l\n"
                + "Locker 4 (30 l): free\n"
                + "Locker 5 (50 l): S4, bag 40 l, empty 10 l\n"
                + "Locker 6 (80 l): S7, bag 40 l, empty 40 l\n"
                + "Occupied lockers: 5 of 6\n"
                + "Free volume: 30 l\n"
                + "Occupied volume: 180 l (bags 115 l, empty 65 l)";
        test("day 230789", day);
        test("day 12", "Error: a barcode must have 6 digits");

        testRaw("3\n10 0 30\n", "Error: a locker size must be 1-100");
        testRaw("2\n10 x\n", "Error: a locker size must be a whole number");
        testRaw("0\n", "Error: the number of lockers must be 1-1000");
        testRaw("", "Error: the number of lockers is missing");

        System.out.println();
        System.out.println(passed + " of " + number + " tests passed");
    }

    private static void test(String commands, String expected) throws Exception {
        String actual = run(SETUP + commands + "\n");
        if (actual.startsWith(SETUP_OUTPUT)) {
            actual = actual.substring(SETUP_OUTPUT.length());
        }
        show(commands, expected, actual);
    }

    private static void testRaw(String input, String expected) throws Exception {
        show(input, expected, run(input));
    }

    private static void show(String input, String expected, String actual) {
        number++;
        actual = actual.trim();
        boolean ok = actual.equals(expected);
        if (ok) {
            passed++;
        }
        System.out.println("#" + number + " " + (ok ? "PASS" : "FAIL"));
        System.out.println("  input:    " + input.trim().replace("\n", " | "));
        System.out.println("  expected: " + expected.replace("\n", " | "));
        System.out.println("  actual:   " + actual.replace("\r", "").replace("\n", " | "));
    }

    private static String run(String input) throws Exception {
        PrintStream oldOut = System.out;
        java.io.InputStream oldIn = System.in;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(buffer, true, "UTF-8"));
            Main.main(new String[0]);
        } catch (Throwable t) {
            return "The program crashed: " + t;
        } finally {
            System.setOut(oldOut);
            System.setIn(oldIn);
        }
        return buffer.toString("UTF-8").replace("\r\n", "\n");
    }
}
