import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ArchiveWritingTest {

    public static void main(String[] args) throws Exception {

        byte[] data = {65, 66, 67, 65};

        
        int[] frequencies = HuffCompression.getFrequencies(data);

        ByteNode root = HuffCompression.buildTree(frequencies);

        String[] codes = HuffCompression.generateCodes(root);

        
        byte[] packedData = HuffCompression.packBits(data, codes);

        HuffCompression.writeArchive(
                "test.huf",
                data,
                frequencies,
                packedData
        );

        System.out.println("Archive created successfully!");

        
        // The header the assignment expects for these four bytes
        String expectedHeader = "HUF1\n3\n65 2\n66 1\n67 1\n";

        byte[] file = Files.readAllBytes(Path.of("test.huf"));
        String text = new String(file, StandardCharsets.ISO_8859_1);

        System.out.println("Header correct: " + text.startsWith(expectedHeader));

        int payloadLength = file.length - expectedHeader.length();
        System.out.println("Payload length: " + payloadLength);
    }
}
