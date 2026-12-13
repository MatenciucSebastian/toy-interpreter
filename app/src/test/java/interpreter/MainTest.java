package interpreter;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {
    /** What Main prints when the user types the input and then closes it. */
    private static String outputOfMainWith(String input) {
        InputStream in = System.in;
        PrintStream out = System.out;
        var captured = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(captured));
            Main.main(new String[0]);
        } finally {
            System.setIn(in);
            System.setOut(out);
        }
        return captured.toString();
    }

    @Test
    void illTypedExamplesAreReportedAndAreNotInTheMenu() {
        String output = outputOfMainWith("12\n");
        assertTrue(output.contains("Example 12 rejected by the type checker: "
                + "assignment v=true: the variable has type int, the expression has type bool"));
        for (int i = 1; i <= 18; i++) {
            assertEquals(i > 11, output.contains("Example " + i + " rejected by the type checker: "), "example " + i);
            assertEquals(i <= 11, output.contains(String.format("%4d : ", i)), "example " + i);
        }
        assertTrue(output.contains("Invalid option"));          // option 12 does not exist
    }
}
