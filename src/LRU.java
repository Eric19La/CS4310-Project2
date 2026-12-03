import java.nio.file.*;
import java.util.*;

/**
 * LRU page replacement simulator.
 * The victim is the resident page whose last use is the oldest.
 * Implementation: lastUsed[page] stores the index of the most recent reference;
 * on a fault with full frames, the frame with the smallest lastUsed value is replaced.
 *
 * Usage:
 *   java LRU TestingData.txt                 -> average faults for frames 3..6
 *   java LRU TestingData.txt trace N F       -> detailed table for string N (1-based), F frames
 *   java LRU ref STRING F                    -> detailed table for a given string
 */
public class LRU {
    static final int PAGES = 8;

    /** Simulates LRU; if trace is true prints the frame table. Returns the number of page faults. */
    static int simulate(String ref, int numFrames, boolean trace) {
        int[] frames = new int[numFrames];
        Arrays.fill(frames, -1);
        int[] lastUsed = new int[PAGES];
        boolean[] resident = new boolean[PAGES];
        int used = 0, faults = 0;
        StringBuilder[] rows = new StringBuilder[numFrames];
        StringBuilder head = new StringBuilder(), mark = new StringBuilder();
        for (int i = 0; i < numFrames; i++) rows[i] = new StringBuilder();

        for (int i = 0; i < ref.length(); i++) {
            int p = ref.charAt(i) - '0';
            boolean fault = !resident[p];
            if (fault) {
                faults++;
                int slot;
                if (used < numFrames) {
                    slot = used++;
                } else {
                    slot = 0;
                    for (int f = 1; f < numFrames; f++)
                        if (lastUsed[frames[f]] < lastUsed[frames[slot]]) slot = f;
                    resident[frames[slot]] = false;
                }
                frames[slot] = p;
                resident[p] = true;
            }
            lastUsed[p] = i;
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
            System.out.printf("LRU, %d frames: average page faults = %.2f%n", f, (double) total / data.size());
        }
    }
}
