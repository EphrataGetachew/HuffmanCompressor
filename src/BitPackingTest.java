public class BitPackingTest {

    public static void main(String[] args) {

        byte[] data = {65, 66, 67, 65};

        String[] codes = new String[256];

        codes[65] = "0";   
        codes[66] = "10";  
        codes[67] = "11";  

        byte[] packed = HuffCompression.packBits(data, codes);

        System.out.println("Packed byte count: " + packed.length);

        for (byte b : packed) {

            int value = Byte.toUnsignedInt(b);

            System.out.println("Decimal: " + value);

            System.out.println(
                "Binary: " +
                String.format("%8s", Integer.toBinaryString(value))
                    .replace(' ', '0')
            );
        }
    }
}

