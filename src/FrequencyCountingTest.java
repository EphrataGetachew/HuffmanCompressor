public class FrequencyCountingTest {

    public static void main(String[] args) {

        byte[] data = {65, 66, 65, 67, 65, 66};

        int[] frequencies = HuffCompression.getFrequencies(data);

        System.out.println("A: " + frequencies[65]);
        System.out.println("B: " + frequencies[66]);
        System.out.println("C: " + frequencies[67]);

        byte[] binaryData = {(byte) 195, (byte) 200};

        int[] binaryFrequencies =
                HuffCompression.getFrequencies(binaryData);

        System.out.println("195: " + binaryFrequencies[195]);
        System.out.println("200: " + binaryFrequencies[200]);

        byte[] emptyData = {};

        int[] emptyFrequencies =
                HuffCompression.getFrequencies(emptyData);

        System.out.println("Empty input: " + emptyFrequencies[65]);
    }
}