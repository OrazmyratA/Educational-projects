import java.util.*;

public class PirateDinoIslands {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        int n = scanner.nextInt();
        int m = scanner.nextInt();

        long[] values = new long[n];
        for (int i = 0; i < n; i++) {
            values[i] = scanner.nextLong();
        }

        List<List<Integer>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }

        for (int i = 0; i < m; i++) {
            int u = scanner.nextInt() - 1;
            int v = scanner.nextInt() - 1;
            adj.get(u).add(v);
            adj.get(v).add(u);
        }

        long maxTreasure = 0;

        // dp[mask][last_island] will store the maximum treasure
        // collected visiting islands represented by the mask, ending at last_island.
        long[][] dp = new long[1 << n][n];

        // Initialize DP table with a very small value to represent unreachable states.
        // Using -1 is problematic if treasure values can be negative, but here v_i >= 1.
        // A better approach would be to use a sentinel value or a boolean visited array.
        // For simplicity, and given v_i >= 1, -1 is fine if we handle it correctly.
        for (int i = 0; i < (1 << n); i++) {
            Arrays.fill(dp[i], -1);
        }

        // Base case: Start at island 1 (index 0).
        dp[1][0] = values[0];
        maxTreasure = values[0]; // Initialize with the treasure of the starting island

        // Iterate through all possible masks.
        for (int mask = 1; mask < (1 << n); mask++) {
            // Iterate through all possible last islands in the current path.
            for (int lastIsland = 0; lastIsland < n; lastIsland++) {
                // If the current state (mask, lastIsland) is reachable.
                if (dp[mask][lastIsland] != -1) {
                    // This dp[mask][lastIsland] itself represents a valid path's treasure.
                    // We need to consider this as a potential maximum.
                    maxTreasure = Math.max(maxTreasure, dp[mask][lastIsland]);

                    // Try to extend the path to a new island.
                    for (int nextIsland : adj.get(lastIsland)) {
                        // Check if nextIsland has not been visited yet in this path (i.e., bit is 0).
                        if (((mask >> nextIsland) & 1) == 0) {
                            int newMask = mask | (1 << nextIsland);
                            long newTreasure = dp[mask][lastIsland] + values[nextIsland];

                            // Update if this new path is better to reach 'nextIsland' with 'newMask'.
                            if (newTreasure > dp[newMask][nextIsland]) {
                                dp[newMask][nextIsland] = newTreasure;
                                // We don't need to update maxTreasure here directly anymore,
                                // as it will be updated when we process the newMask state.
                            }
                        }
                    }
                }
            }
        }

        System.out.println(maxTreasure);

        scanner.close();
    }
}