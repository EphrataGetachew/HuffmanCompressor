import java.util.*;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;

public class HuffCompression {

    
    public static int[] getFrequencies(byte[] data) {

        int[] frequencies = new int[256];

        for (byte b : data) {
            int value = Byte.toUnsignedInt(b);
            frequencies[value]++;
        }

        return frequencies;
    }

    
    public static ByteNode buildTree(int[] frequencies) {

        PriorityQueue<ByteNode> queue = new PriorityQueue<>((a, b) -> {

            if (a.frequency != b.frequency) {
                return Integer.compare(a.frequency, b.frequency);
            }

            return Integer.compare(a.smallest, b.smallest);
        });

        for (int i = 0; i < 256; i++) {

            if (frequencies[i] > 0) {
                queue.add(new ByteNode((byte) i, frequencies[i]));
            }
        }

        if (queue.isEmpty()) {
            return null;
        }

        while (queue.size() > 1) {

            ByteNode first = queue.remove();
            ByteNode second = queue.remove();

            queue.add(new ByteNode(first, second));
        }

        return queue.remove();
    }

    
    public static String[] generateCodes(ByteNode root) {

        String[] codes = new String[256];

        if (root == null) {
            return codes;
        }

        if (root.isLeaf()) {
            codes[root.smallest] = "0";
            return codes;
        }

        findCodes(root, "", codes);

        return codes;
    }

    private static void findCodes(ByteNode node, String path, String[] codes) {

        if (node.isLeaf()) {
            codes[node.smallest] = path;
            return;
        }

        findCodes(node.left, path + "0", codes);
        findCodes(node.right, path + "1", codes);
    }

    
    public static byte[] packBits(byte[] data, String[] codes) {

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        int currentByte = 0;
        int bitCount = 0;

        for (byte b : data) {

            int value = Byte.toUnsignedInt(b);
            String code = codes[value];

            if (code == null) {
                throw new IllegalArgumentException("Missing Huffman code");
            }

            for (int i = 0; i < code.length(); i++) {

                int bit = code.charAt(i) - '0';

                currentByte = (currentByte << 1) | bit;
                bitCount++;

                if (bitCount == 8) {

                    output.write(currentByte);

                    currentByte = 0;
                    bitCount = 0;
                }
            }
        }

        if (bitCount > 0) {

            currentByte = currentByte << (8 - bitCount);

            output.write(currentByte);
        }

        return output.toByteArray();
    }

    public static void writeArchive(
            String fileName,
            byte[] data,
            int[] frequencies,
            byte[] packedData) throws IOException {

        try (DataOutputStream output =
                     new DataOutputStream(new FileOutputStream(fileName))) {

            
            output.writeBytes("HUF1");

            
            for (int frequency : frequencies) {
                output.writeInt(frequency);
            }

            
            output.write(packedData);
        }
    }
   
    public static ArchiveData readArchive(String fileName) throws IOException {

        try (DataInputStream input =
                    new DataInputStream(new FileInputStream(fileName))) {

            // Read the magic header
            byte[] magic = new byte[4];
            input.readFully(magic);

            String header = new String(magic);

            if (!header.equals("HUF1")) {
                throw new IOException("Invalid archive format");
            }

            // Read the 256 frequency values
            int[] frequencies = new int[256];

            for (int i = 0; i < 256; i++) {
                frequencies[i] = input.readInt();
            }

            // Read the compressed payload
            byte[] packedData = input.readAllBytes();

            // Return the extracted archive information
            return new ArchiveData(frequencies, packedData);
        }
    }
  public static byte[] decode(ArchiveData archive) throws IOException{
    ByteNode root = buildTree(archive.frequencies);
    ByteArrayOutputStream output = new ByteArrayOutputStream();

    if(root == null){
      return output.toByteArray();
    }

    int total = root.frequency;

    if(root.isLeaf()){
      for(int i =0 ; i< total; i++){
        output.write(root.value);
      }
      return output.toByteArray();
    }
    ByteNode node = root;
    int written = 0;

    for(byte b : archive.packedData){
      for(int seat = 0; seat <8 && written < total ; seat++){
        int bit = (b >> (7 - seat)) & 1;
        if (bit == 0) {
                node = node.left;
            } else {
                node = node.right;
            }
            if (node.isLeaf()) {
                output.write(node.value);
                written++;
                node = root;
            }
      }
    }
    if (written < total) {
        throw new IOException("Archive is damaged: data ends too early");
    }
    return output.toByteArray();
  }

}

