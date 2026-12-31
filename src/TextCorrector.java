import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * PROBLEM 2: Repair a damaged text (spaces lost, some letters replaced by '?').
 *
 *   "THE?ESEARCHER"  ->  "THE RESEARCHER"
 *
 * Algorithm: BACKTRACKING, longest word first.
 *
 *   solve(i):                       // can text[i..end] be split into dictionary words?
 *       if i == end: success
 *       for each dictionary word w that fits at i, LONGEST FIRST    (longest = highest confidence)
 *           put w in the answer
 *           if solve(i + length(w)): success
 *           remove w                                                (backtrack: try a shorter word)
 *       fail
 *
 * Extra optimisation (memoisation): if solve(i) failed once, it will ALWAYS fail
 * (the result only depends on i, not on how we got there), so we remember
 * deadEnd[i] = true and never try position i again. This turns the exponential
 * worst case into a polynomial one.
 *
 * Time (n = text length, L = longest dictionary word):
 *   without deadEnd : exponential, O(2^n) in the worst case
 *   with deadEnd    : each position is solved at most once, trying at most L lengths
 *                     -> O(n * L) trie steps  (times up to 26 branches for each '?')
 */
public class TextCorrector {

    private final Trie dictionary;
    private String text;
    private boolean[] deadEnd;
    private List<String> words;
    private int backtracks;

    private boolean showSteps;
    private List<String> steps;

    public TextCorrector(Trie dictionary) {
        this.dictionary = dictionary;
    }

    /** The answer for one text. */
    public static class Result {
        public final List<String> words;   // null if the text can't be repaired
        public final int backtracks;
        public final List<String> steps;

        Result(List<String> words, int backtracks, List<String> steps) {
            this.words = words;
            this.backtracks = backtracks;
            this.steps = steps;
        }

        public String sentence() {
            if (words == null) return "(no valid correction exists)";
            StringBuilder sb = new StringBuilder();
            for (String w : words) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(w);
            }
            return sb.toString();
        }
    }

    public Result correct(String damagedText, boolean showSteps) {
        this.text = damagedText.toUpperCase().replace(" ", "");
        this.deadEnd = new boolean[text.length() + 1];
        this.words = new ArrayList<>();
        this.backtracks = 0;
        this.showSteps = showSteps;
        this.steps = new ArrayList<>();

        boolean ok = solve(0);
        return new Result(ok ? new ArrayList<>(words) : null, backtracks, steps);
    }

    private boolean solve(int i) {
        if (i == text.length()) return true;
        if (deadEnd[i]) {
            log(i, "position " + i + " already known to fail -> skip");
            return false;
        }

        List<String> candidates = dictionary.wordsStartingAt(text, i);
        // Longest first = highest confidence. Ties: alphabetical, so the output is always the same.
        Collections.sort(candidates, new Comparator<String>() {
            public int compare(String a, String b) {
                if (a.length() != b.length()) return b.length() - a.length();
                return a.compareTo(b);
            }
        });

        if (candidates.isEmpty()) {
            log(i, "no dictionary word starts with \"" + text.substring(i) + "\"");
        }

        for (String w : candidates) {
            log(i, "try \"" + w + "\"");
            words.add(w);
            if (solve(i + w.length())) return true;
            words.remove(words.size() - 1);
            backtracks++;
            log(i, "\"" + w + "\" leads nowhere -> backtrack");
        }

        deadEnd[i] = true;
        return false;
    }

    private void log(int i, String msg) {
        if (!showSteps) return;
        StringBuilder indent = new StringBuilder();
        for (int k = 0; k < words.size(); k++) indent.append("  ");
        steps.add(indent + "[" + i + "] " + msg);
    }
}
