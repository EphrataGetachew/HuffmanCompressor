import java.util.Arrays;

public class DecodingTest {

    public static void main(String[] args) throws Exception {

        check("BANANA", "BANANA".getBytes());
        check("ABCD", "ABCD".getBytes());
        check("1000 A's", "A".repeat(1000).getBytes());
        check("Empty", new byte[0]);

        byte[] all = new byte[256];
        for (int i = 0; i < 256; i++) {
            all[i] = (byte) i;
        }
        check("All 256 bytes", all);
    }

    static void check(String name, byte[] original) throws Exception {
        int[] frequencies = HuffCompression.getFrequencies(original);
        ByteNode root = HuffCompression.buildTree(frequencies);
        String[] codes = HuffCompression.generateCodes(root);
        byte[] packed = HuffCompression.packBits(original, codes);

        ArchiveData archive = new ArchiveData(frequencies, packed);
        byte[] restored = HuffCompression.decode(archive);

        System.out.println(name + ": " + Arrays.equals(original, restored));
    }
}
