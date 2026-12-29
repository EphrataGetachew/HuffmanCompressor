import java.util.*;

public class HuffCompression {

    public static int[] getFrequencies(byte[] data) {

        int[] frequencies = new int[256];

        for (byte b : data) {
            int value = Byte.toUnsignedInt(b);
            frequencies[value]++;
        }

        return frequencies;
    }
  public static ByteNode buildTree(int[]frequencies){
    PriorityQueue<ByteNode> queue = new PriorityQueue<>((a, b) -> {
      if(a.frequency != b.frequency){
        return Integer.compare(a.frequency, b.frequency);
      }
      return Integer.compare(a.smallest, b.smallest);
    });
  

  for (int i = 0;i < 256; i++){
    if(frequencies[i]>0){
      queue.add(new ByteNode((byte) i , frequencies[i]));
    }
  }
  if(queue.isEmpty()){
      return null;
    }
  while (queue.size() > 1){
      ByteNode first = queue.remove();
      ByteNode second = queue.remove();

      queue.add(new ByteNode(first, second));
  }
    return queue.remove();
  }

}
