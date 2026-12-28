public class ByteNode {

    byte value;
    int frequency;

    ByteNode left;
    ByteNode right;

   
    public ByteNode(byte value, int frequency) {
        this.value = value;
        this.frequency = frequency;
        this.left = null;
        this.right = null;
    }

    
    public ByteNode(ByteNode left, ByteNode right) {
        this.left = left;
        this.right = right;

        this.frequency = left.frequency + right.frequency;
    }

    
    public boolean isLeaf() {
        return left == null && right == null;
    }
}