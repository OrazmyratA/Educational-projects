import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Stack;
import java.util.StringTokenizer;

public class PlatformDestructionWithStack {

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        int n = Integer.parseInt(br.readLine());

        int[] heights = new int[n];
        StringTokenizer st = new StringTokenizer(br.readLine());
        for (int i = 0; i < n; i++) {
            heights[i] = Integer.parseInt(st.nextToken());
        }

        int[] destructionTimes = new int[n];
        Arrays.fill(destructionTimes, -1);

        Stack<Integer> evenStack = new Stack<>();
        Stack<Integer> oddStack = new Stack<>();

        for (int i = n - 1; i >= 0; i--) {
            if (i % 2 == 0) { // Even index
                while (!evenStack.isEmpty() && heights[evenStack.peek()] <= heights[i]) {
                    evenStack.pop(); // Remove elements not greater than the current element
                }
                if (!evenStack.isEmpty()) {
                    destructionTimes[i] = evenStack.peek() - i; // Store the index difference
                }
                evenStack.push(i); // Push the current index
            } else { // Odd index
                while (!oddStack.isEmpty() && heights[oddStack.peek()] <= heights[i]) {
                    oddStack.pop(); // Remove elements not greater than the current element
                }
                if (!oddStack.isEmpty()) {
                    destructionTimes[i] = oddStack.peek() - i; // Store the index difference
                }
                oddStack.push(i); // Push the current index
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(destructionTimes[i]).append(" ");
        }
        System.out.println(sb.toString().trim());
    }
}