public class ByteNode {

    byte value;
    int frequency;
    int smallest;

    ByteNode left;
    ByteNode right;

   
    public ByteNode(byte value, int frequency) {
        this.value = value;
        this.frequency = frequency;
        this.smallest = Byte.toUnsignedInt(value);
        this.left = null;
        this.right = null;
    }

    
    public ByteNode(ByteNode left, ByteNode right) {
        this.left = left;
        this.right = right;

        this.frequency = left.frequency + right.frequency;
        this.smallest = Math.min(left.smallest, right.smallest);
    }

    
    public boolean isLeaf() {
        return left == null && right == null;
    }
}
