import java.util.*;
import java.io.*;




    public class Main {
        static List<Integer>[] graph;
        static int[] discoveryTime;
        static int[] lowTime;
        static boolean[] visited;
        static int timer;
        static boolean[] isBridge;
        static int[] componentId;
        static int compCount;
        static List<int[]> edges;
        static Map<Long, Integer> edgeMap;

        public static void main(String[] args) throws Exception {
            BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
            PrintWriter pw = new PrintWriter(System.out);
            StringTokenizer st = new StringTokenizer(br.readLine());

            int n = Integer.parseInt(st.nextToken());
            int k = Integer.parseInt(st.nextToken());

            graph = new ArrayList[n + 1];
            for (int i = 1; i <= n; i++) graph[i] = new ArrayList<>();

            edges = new ArrayList<>();
            edgeMap = new HashMap<>();

            for (int i = 0; i < k; i++) {
                st = new StringTokenizer(br.readLine());
                int u = Integer.parseInt(st.nextToken());
                int v = Integer.parseInt(st.nextToken());
                graph[u].add(v);
                graph[v].add(u);
                edges.add(new int[]{u, v});
                long key = ((long) Math.min(u, v) << 20) + Math.max(u, v);
                edgeMap.put(key, i);
            }

            discoveryTime = new int[n + 1];
            lowTime = new int[n + 1];
            visited = new boolean[n + 1];
            componentId = new int[n + 1];
            isBridge = new boolean[k];
            timer = 0;
            compCount = 0;

            for (int i = 1; i <= n; i++) {
                if (!visited[i]) findBridges(i, -1);
            }

            Arrays.fill(visited, false);
            for (int i = 1; i <= n; i++) {
                if (!visited[i]) assignComponentsBFS(i, compCount++);
            }

            // Build bridge-tree (forest if original graph disconnected)
            List<Integer>[] compGraph = new ArrayList[compCount];
            for (int i = 0; i < compCount; i++) compGraph[i] = new ArrayList<>();
            for (int i = 0; i < k; i++) {
                if (isBridge[i]) {
                    int u = edges.get(i)[0];
                    int v = edges.get(i)[1];
                    int a = componentId[u];
                    int b = componentId[v];
                    compGraph[a].add(b);
                    compGraph[b].add(a);
                }
            }

            if (compCount == 1) {
                // already 2-edge-connected
                pw.println(0);
                pw.close();
                return;
            }

            // representatives for components
            int[] rep = new int[compCount];
            Arrays.fill(rep, -1);
            for (int i = 1; i <= n; i++) if (rep[componentId[i]] == -1) rep[componentId[i]] = i;

            // For each tree in compGraph collect stubs: leaves contribute 1, isolated node contributes 2
            boolean[] seen = new boolean[compCount];
            List<Integer> stubs = new ArrayList<>();
            for (int i = 0; i < compCount; i++) {
                if (seen[i]) continue;
                Queue<Integer> q = new LinkedList<>();
                List<Integer> nodes = new ArrayList<>();
                seen[i] = true;
                q.add(i);
                while (!q.isEmpty()) {
                    int u = q.poll();
                    nodes.add(u);
                    for (int v : compGraph[u]) if (!seen[v]) { seen[v] = true; q.add(v); }
                }
                if (nodes.size() == 1 && compGraph[nodes.get(0)].size() == 0) {
                    // isolated component: needs two stubs
                    stubs.add(rep[nodes.get(0)]);
                    stubs.add(rep[nodes.get(0)]);
                } else {
                    for (int u : nodes) if (compGraph[u].size() == 1) stubs.add(rep[u]);
                }
            }

            int S = stubs.size();
            if (S == 0) {
                pw.println(0);
                pw.close();
                return;
            }

            int m = (S + 1) / 2;
            pw.println(m);
            for (int i = 0; i < m; i++) {
                int a = stubs.get(i);
                int b = stubs.get((i + m) % S);
                pw.println(a + " " + b);
            }

            pw.close();
        }

        static void findBridges(int u, int p) {
            visited[u] = true;
            discoveryTime[u] = lowTime[u] = ++timer;
            for (int v : graph[u]) {
                if (v == p) continue;
                if (!visited[v]) {
                    findBridges(v, u);
                    lowTime[u] = Math.min(lowTime[u], lowTime[v]);
                    if (lowTime[v] > discoveryTime[u]) {
                        long key = ((long) Math.min(u, v) << 20) + Math.max(u, v);
                        Integer idx = edgeMap.get(key);
                        if (idx != null) isBridge[idx] = true;
                    }
                } else {
                    lowTime[u] = Math.min(lowTime[u], discoveryTime[v]);
                }
            }
        }

        static void assignComponentsBFS(int start, int compId) {
            Queue<Integer> q = new LinkedList<>();
            q.add(start);
            visited[start] = true;
            componentId[start] = compId;
            while (!q.isEmpty()) {
                int u = q.poll();
                for (int v : graph[u]) {
                    if (!visited[v]) {
                        long key = ((long) Math.min(u, v) << 20) + Math.max(u, v);
                        Integer idx = edgeMap.get(key);
                        if (idx != null && !isBridge[idx]) {
                            visited[v] = true;
                            componentId[v] = compId;
                            q.add(v);
                        }
                    }
                }
            }
        }
    }