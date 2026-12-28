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
}