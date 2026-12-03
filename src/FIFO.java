import java.nio.file.*;
import java.util.*;

/**
 * FIFO page replacement simulator.
 * The victim is always the page that has been in memory the longest.
 * Implementation: frames[] is used as a circular queue; 'next' points to the oldest page.
 * A resident[] boolean array gives O(1) hit checks (pages are 0..7).
 *
 * Usage:
 *   java FIFO TestingData.txt                 -> average faults for frames 3..6
 *   java FIFO TestingData.txt trace N F       -> detailed table for string N (1-based), F frames
 *   java FIFO ref STRING F                    -> detailed table for a given string
 */
public class FIFO {
    static final int PAGES = 8;

    /** Simulates FIFO; if trace is true prints the frame table. Returns the number of page faults. */
    static int simulate(String ref, int numFrames, boolean trace) {
        int[] frames = new int[numFrames];
        Arrays.fill(frames, -1);
        boolean[] resident = new boolean[PAGES];
        int next = 0, faults = 0;
        StringBuilder[] rows = new StringBuilder[numFrames];
        StringBuilder head = new StringBuilder(), mark = new StringBuilder();
        for (int i = 0; i < numFrames; i++) rows[i] = new StringBuilder();

        for (int i = 0; i < ref.length(); i++) {
            int p = ref.charAt(i) - '0';
            boolean fault = !resident[p];
            if (fault) {
                faults++;
                if (frames[next] != -1) resident[frames[next]] = false;
                frames[next] = p;
                resident[p] = true;
                next = (next + 1) % numFrames;
            }
            if (trace) {
                head.append(p).append(' ');
                mark.append(fault ? "F " : "  ");
                for (int f = 0; f < numFrames; f++)
                    rows[f].append(frames[f] == -1 ? "- " : frames[f] + " ");
            }
        }
        if (trace) {
            System.out.println("Ref:     " + head);
            for (int f = 0; f < numFrames; f++) System.out.println("Frame " + (f + 1) + ": " + rows[f]);
            System.out.println("Fault:   " + mark);
            System.out.println("Page faults: " + faults);
        }
        return faults;
    }

    public static void main(String[] args) throws Exception {
        if (args.length >= 3 && args[0].equals("ref")) {
            simulate(args[1], Integer.parseInt(args[2]), true);
            return;
        }
        List<String> data = Files.readAllLines(Paths.get(args[0]));
        data.removeIf(s -> s.trim().isEmpty());
        if (args.length >= 4 && args[1].equals("trace")) {
            simulate(data.get(Integer.parseInt(args[2]) - 1).trim(), Integer.parseInt(args[3]), true);
            return;
        }
        for (int f = 3; f <= 6; f++) {
            long total = 0;
            for (String s : data) total += simulate(s.trim(), f, false);
            System.out.printf("FIFO, %d frames: average page faults = %.2f%n", f, (double) total / data.size());
        }
    }
}
