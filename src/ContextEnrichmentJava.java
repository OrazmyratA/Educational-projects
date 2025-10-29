import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

public class ContextEnrichmentJava {

    static class DSU {
        private final int[] parent;
        private final int[] rank;
        private int numSets;

        public DSU(int n) {
            parent = new int[n];
            rank = new int[n];
            numSets = n;
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                rank[i] = 0;
            }
        }

        public int find(int i) {
            if (parent[i] == i) {
                return i;
            }
            return parent[i] = find(parent[i]);
        }

        public void unite(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                if (rank[rootI] < rank[rootJ]) {
                    parent[rootI] = rootJ;
                } else if (rank[rootI] > rank[rootJ]) {
                    parent[rootJ] = rootI;
                } else {
                    parent[rootJ] = rootI;
                    rank[rootI]++;
                }
                numSets--;
            }
        }

        public int getNumSets() {
            return numSets;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        int n = Integer.parseInt(br.readLine());

        List<String[]> promptsWords = new ArrayList<>();
        Map<String, List<Integer>> wordToPromptIndices = new HashMap<>();

        for (int i = 0; i < n; i++) {
            int m = Integer.parseInt(br.readLine());
            String line = br.readLine();
            String[] wordsArray = line.split(" ");
            promptsWords.add(wordsArray);

            for (String word : wordsArray) {
                if (!word.isEmpty()) {
                    wordToPromptIndices.computeIfAbsent(word, k -> new ArrayList<>()).add(i);
                }
            }
        }

        DSU dsu = new DSU(n);

        for (List<Integer> indices : wordToPromptIndices.values()) {
            if (indices.size() > 1) {
                int firstIndex = indices.getFirst();
                for (int j = 1; j < indices.size(); j++) {
                    dsu.unite(firstIndex, indices.get(j));
                }
            }
        }

        int numContexts = dsu.getNumSets();
        List<Set<String>> contextWords = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            contextWords.add(new HashSet<>());
        }

        for (int i = 0; i < n; i++) {
            int root = dsu.find(i);
            String[] words = promptsWords.get(i);
            for (String word : words) {
                if (!word.isEmpty()) {
                    contextWords.get(root).add(word);
                }
            }
        }

        int maxSize = 0;
        for (int i = 0; i < n; i++) {
            if (dsu.parent[i] == i) { // Ensure we are looking at root
                maxSize = Math.max(maxSize, contextWords.get(i).size());
            }

        }

        System.out.println(numContexts + " " + maxSize);
    }
}