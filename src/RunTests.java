import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class RunTests {

    static final Path FOLDER = Path.of("test_output");
    static final String BANANA_HEADER = "HUF1\n3\n65 3\n66 1\n78 2\n";

    static boolean allPassed = true;

    public static void main(String[] args) throws Exception {

        Files.createDirectories(FOLDER);

        byte[] allBytes = new byte[256];
        for (int i = 0; i < 256; i++) {
            allBytes[i] = (byte) i;
        }

        byte[] empty = roundTrip("empty", new byte[0]);
        check("archive is 7 bytes", empty.length == 7);

        byte[] repeated = roundTrip("repeated", text("A".repeat(1000)));
        check("header only, no payload",
                Arrays.equals(repeated, text("HUF1\n1\n65 1000\n")));

        byte[] banana = roundTrip("banana", text("BANANA"));
        check("header and payload 9B 00",
                Arrays.equals(banana, archive(BANANA_HEADER, 0x9B, 0x00)));

        byte[] abcd = roundTrip("abcd", text("ABCD"));
        check("payload is one byte, 1B",
                Arrays.equals(abcd, archive("HUF1\n4\n65 1\n66 1\n67 1\n68 1\n", 0x1B)));

        roundTrip("binary", allBytes);

        byte[] big = roundTrip("banana1000", text("BANANA".repeat(1000)));
        check("archive is below 6000 bytes", big.length < 6000);

        damaged("bad_signature", archive("HUF2\n3\n65 3\n66 1\n78 2\n", 0x9B, 0x00));
        damaged("missing_line", archive("HUF1\n3\n65 3\n78 2\n", 0x9B, 0x00));
        damaged("missing_byte", archive(BANANA_HEADER, 0x9B));

        System.out.println();
        if (allPassed) {
            System.out.println("ALL TESTS PASSED");
        } else {
            System.out.println("SOME TESTS FAILED");
            System.exit(1);
        }
    }

    static byte[] roundTrip(String name, byte[] original) throws Exception {
        System.out.println("--- " + name);

        Path input = FOLDER.resolve(name + ".txt");
        Path archive = FOLDER.resolve(name + ".huf");
        Path output = FOLDER.resolve(name + ".out");

        Files.write(input, original);
        Files.deleteIfExists(archive);
        Files.deleteIfExists(output);

        int compressResult = runHuff("compress", input, archive);
        int decompressResult = runHuff("decompress", archive, output);

        boolean same = compressResult == 0
                && decompressResult == 0
                && Files.exists(output)
                && Arrays.equals(original, Files.readAllBytes(output));
        check("restored file is identical", same);

        if (!Files.exists(archive)) {
            return new byte[0];
        }
        return Files.readAllBytes(archive);
    }

    static void damaged(String name, byte[] content) throws Exception {
        System.out.println("--- " + name);

        Path archive = FOLDER.resolve(name + ".huf");
        Path output = FOLDER.resolve(name + ".out");

        Files.write(archive, content);
        Files.deleteIfExists(output);

        int result = runHuff("decompress", archive, output);
        check("gives an error, saves nothing", result == 1 && !Files.exists(output));
    }

    static int runHuff(String command, Path input, Path output)
            throws IOException, InterruptedException {

        String java = System.getProperty("java.home")
                + File.separator + "bin" + File.separator + "java";

        ProcessBuilder builder = new ProcessBuilder(
                java, "-cp", System.getProperty("java.class.path"),
                "Huff", command, input.toString(), output.toString());

        builder.redirectErrorStream(true);
        builder.redirectOutput(ProcessBuilder.Redirect.INHERIT);

        return builder.start().waitFor();
    }

    static void check(String what, boolean passed) {
        if (passed) {
            System.out.println("PASS  " + what);
        } else {
            System.out.println("FAIL  " + what);
            allPassed = false;
        }
    }

    static byte[] text(String s) {
        return s.getBytes(StandardCharsets.US_ASCII);
    }

    static byte[] archive(String header, int... payload) {
        byte[] start = text(header);
        byte[] result = Arrays.copyOf(start, start.length + payload.length);

        for (int i = 0; i < payload.length; i++) {
            result[start.length + i] = (byte) payload[i];
        }
        return result;
    }
}
