public class CodeGenerationTest {

    public static void main(String[] args) {

        printCodes("BANANA");
        printCodes("ABCD");
        printCodes("AAAA");
        printCodes("");
    }

    static void printCodes(String text) {
        int[] frequencies = HuffCompression.getFrequencies(text.getBytes());
        ByteNode root = HuffCompression.buildTree(frequencies);
        String[] codes = HuffCompression.generateCodes(root);

        System.out.println("Text: " + text);
        for (int i = 0; i < 256; i++) {
            if (codes[i] != null) {
                System.out.println((char) i + " = " + codes[i]);
            }
        }
    }
}
