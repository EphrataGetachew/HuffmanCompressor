import java.io.FileInputStream;
import java.io.DataInputStream;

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

        
        try (DataInputStream input =
                     new DataInputStream(new FileInputStream("test.huf"))) {

            byte[] magic = new byte[4];
            input.readFully(magic);

            System.out.println("Magic: " + new String(magic));

            int totalFrequency = 0;

            for (int i = 0; i < 256; i++) {
                totalFrequency += input.readInt();
            }

            System.out.println("Total frequency: " + totalFrequency);

            byte[] payload = input.readAllBytes();

            System.out.println("Payload length: " + payload.length);
        }
    }
}

