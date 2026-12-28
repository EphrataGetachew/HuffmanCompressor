public class ByteNodeTest {

    public static void main(String[] args) {

        ByteNode a = new ByteNode((byte) 65, 5);
        ByteNode b = new ByteNode((byte) 66, 8);

        ByteNode parent = new ByteNode(a, b);

        System.out.println("A frequency: " + a.frequency);
        System.out.println("B frequency: " + b.frequency);
        System.out.println("Parent frequency: " + parent.frequency);

        System.out.println("A is leaf: " + a.isLeaf());
        System.out.println("Parent is leaf: " + parent.isLeaf());
    }
}
