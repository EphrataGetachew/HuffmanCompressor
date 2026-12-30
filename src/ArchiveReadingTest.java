public class ArchiveReadingTest {

    public static void main(String[] args) throws Exception {

        ArchiveData archive = HuffCompression.readArchive("test.huf");

       
        int totalFrequency = 0;

        for (int frequency : archive.frequencies) {
            totalFrequency += frequency;
        }

    
        System.out.println("Archive read successfully!");
        System.out.println("Total frequency: " + totalFrequency);
        System.out.println("Packed data length: " + archive.packedData.length);

        System.out.println("A frequency: " + archive.frequencies[65]);
        System.out.println("B frequency: " + archive.frequencies[66]);
        System.out.println("C frequency: " + archive.frequencies[67]);
    }
}