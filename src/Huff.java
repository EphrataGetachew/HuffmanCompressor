import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


public class Huff{
  public static void main(String[] args) {
    if(args.length != 3){
      printUsage();
      System.exit(1);
    }

    try{
    if (args[0].equals("compress")) {
      compress(args[1], args[2]);
        } else if (args[0].equals("decompress")) {
            decompress(args[1], args[2]);
        } else {
            printUsage();
            System.exit(1);
        }
        }catch(IOException e){
      System.err.println("Error: " + e.getMessage());
      System.exit(1);
    }
  }

  static void compress(String input, String output) throws IOException {
    checkReadable(input);
    byte[] data = Files.readAllBytes(Path.of(input));

    int[] frequencies = HuffCompression.getFrequencies(data);
    ByteNode root = HuffCompression.buildTree(frequencies);
    String[] codes = HuffCompression.generateCodes(root);
    byte[] packed = HuffCompression.packBits(data, codes);

    HuffCompression.writeArchive(output, data, frequencies, packed);

    long archiveSize = Files.size(Path.of(output));
    System.out.println("Original size: " + data.length + " bytes");
    System.out.println("Archive size: " + archiveSize + " bytes");

    if (data.length == 0) {
        System.out.println("saved = N/A");
    } else {
        double saved = 100.0 * (1 - (double) archiveSize / data.length);
        System.out.printf("saved: %.2f%%%n", saved);
    }
}
  static void decompress(String input, String output) throws IOException {
    checkReadable(input);
    ArchiveData archive = HuffCompression.readArchive(input);
    byte[] data = HuffCompression.decode(archive);

    Files.write(Path.of(output), data);
    System.out.println("Restored " + data.length + " bytes");
}

static void checkReadable(String name) throws IOException {
    if (!Files.isReadable(Path.of(name))) {
        throw new IOException("Cannot read file: " + name);
    }
}
  static void printUsage() {
        System.err.println("Usage: java Huff compress <input> <output>");
        System.err.println("       java Huff decompress <input> <output>");
    }
}
