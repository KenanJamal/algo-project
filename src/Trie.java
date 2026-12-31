import java.util.ArrayList;
import java.util.List;

/**
 * The dictionary, stored as a Trie (prefix tree).
 *
 * Each node has up to 26 children (A..Z). A word is a path from the root;
 * the node where it ends is marked endOfWord.
 *
 *   Dictionary {THE, THERE, HE}:
 *
 *        root
 *        /  \
 *       T    H
 *       |    |
 *       H    E*        (* = endOfWord)
 *       |
 *       E*
 *       |
 *       R
 *       |
 *       E*
 *
 * Why a Trie and not a simple list?
 *  - To find every word that starts at position i of the text we walk down ONE path,
 *    letter by letter, and collect each endOfWord we pass. We never compare with
 *    words that don't share the prefix.
 *  - A '?' is easy: at that letter, go down ALL children instead of one.
 *  - Insert/lookup of a word of length L costs O(L), no matter how big the dictionary is.
 */
public class Trie {

    private static class Node {
        Node[] child = new Node[26];
        boolean endOfWord;
    }

    private final Node root = new Node();
    private int longestWord = 0;

    public void insert(String word) {
        word = word.toUpperCase();
        Node cur = root;
        for (char ch : word.toCharArray()) {
            int k = ch - 'A';
            if (cur.child[k] == null) cur.child[k] = new Node();
            cur = cur.child[k];
        }
        cur.endOfWord = true;
        longestWord = Math.max(longestWord, word.length());
    }

    public int longestWord() {
        return longestWord;
    }

    /**
     * All dictionary words that can be read starting at text[start].
     * '?' matches any letter, so the returned words have the '?' already replaced.
     *
     * Example: text = "THE?ESEARCHER", start = 0, dictionary {THE, THERE}
     *          returns [THE, THERE]   (THERE uses ? = R)
     */
    public List<String> wordsStartingAt(String text, int start) {
        List<String> found = new ArrayList<>();
        walk(root, text, start, new StringBuilder(), found);
        return found;
    }

    private void walk(Node node, String text, int pos, StringBuilder built, List<String> found) {
        if (node.endOfWord && built.length() > 0) found.add(built.toString());
        if (pos == text.length()) return;

        char ch = text.charAt(pos);
        if (ch == '?') {
            for (int k = 0; k < 26; k++) {                 // '?' = try every letter that continues a word
                if (node.child[k] != null) {
                    built.append((char) ('A' + k));
                    walk(node.child[k], text, pos + 1, built, found);
                    built.deleteCharAt(built.length() - 1);
                }
            }
        } else {
            int k = ch - 'A';
            if (k >= 0 && k < 26 && node.child[k] != null) {
                built.append(ch);
                walk(node.child[k], text, pos + 1, built, found);
                built.deleteCharAt(built.length() - 1);
            }
        }
    }
}
