import java.io.PrintWriter;
import java.util.Random;

/**
 * Generates TestingData.txt: 50 reference strings, each of length 30,
 * with pages drawn uniformly from 0..7. A fixed seed makes the file reproducible.
 * Usage: java GenerateData [outputFile]
 */
public class GenerateData {
    public static void main(String[] args) throws Exception {
        String out = args.length > 0 ? args[0] : "TestingData.txt";
        Random rnd = new Random(4310);
        try (PrintWriter w = new PrintWriter(out)) {
            for (int i = 0; i < 50; i++) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < 30; j++) sb.append(rnd.nextInt(8));
                w.println(sb);
            }
        }
    }
}
