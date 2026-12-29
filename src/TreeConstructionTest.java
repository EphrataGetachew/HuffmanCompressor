public class TreeConstructionTest {

    public static void main(String[] args) {

        byte[] data = "BANANA".getBytes();
        int[] frequencies = HuffCompression.getFrequencies(data);
        ByteNode root = HuffCompression.buildTree(frequencies);

        System.out.println("Root: " + root.frequency);
        System.out.println("Left: " + (char) root.left.value);
        System.out.println("Right group: " + root.right.frequency);
        System.out.println("Right, left: " + (char) root.right.left.value);
        System.out.println("Right, right: " + (char) root.right.right.value);

        ByteNode empty = HuffCompression.buildTree(new int[256]);
        System.out.println("Empty: " + empty);
    }
}
