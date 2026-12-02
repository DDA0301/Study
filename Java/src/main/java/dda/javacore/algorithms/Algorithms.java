package dda.javacore.algorithms;

import java.util.*;

/** Thuật toán Java: tìm kiếm, sắp xếp, mảng, chuỗi, đệ quy, quay lui, DP, greedy, đồ thị, cây. */
public class Algorithms {
    public static void main(String[] args) {
        int[] a = {5, 2, 9, 1, 5, 6};
        System.out.println("linear index 5: " + linearSearch(a, 5));

        int[] sorted = a.clone();
        bubbleSort(sorted);
        System.out.println("Bubble sort: " + Arrays.toString(sorted));

        int[] mergeSorted = a.clone();
        mergeSort(mergeSorted, 0, mergeSorted.length - 1);
        System.out.println("Merge sort: " + Arrays.toString(mergeSorted));

        int[] quick = a.clone();
        quickSort(quick, 0, quick.length - 1);
        System.out.println("Quick sort: " + Arrays.toString(quick));

        int[] binary = {1, 3, 5, 7, 9, 11};
        System.out.println("Binary search 7: " + binarySearch(binary, 7));

        System.out.println("Max subarray: " + maxSubarraySum(new int[]{-2, 1, -3, 4, -1, 2, 1, -5, 4}));
        System.out.println("Two sum [2,7,11,15] target9: " + Arrays.toString(twoSum(new int[]{2,7,11,15}, 9)));
        System.out.println("Sliding window max sum k=3: " + maxWindowSum(new int[]{2,1,5,1,3,2}, 3));

        System.out.println("GCD: " + gcd(48, 18));
        System.out.println("Fibonacci DP 10: " + fibonacci(10));
        System.out.println("Climb stairs 5: " + climbStairs(5));
        System.out.println("Coin change 11: " + coinChange(new int[]{1,2,5}, 11));

        int nQueens = 4;
        List<List<String>> queens = solveNQueens(nQueens);
        System.out.println("N-Queens 4 solutions: " + queens.size());

        int[] coins = {1, 2, 5};
        System.out.println("Coin greedy 11 (coins 1,2,5): " + coinGreedy(coins, 11));

        Map<Integer, List<int[]>> graph = new HashMap<>();
        graph.put(0, List.of(new int[]{1,4}, new int[]{2,1}));
        graph.put(1, List.of(new int[]{3,1}));
        graph.put(2, List.of(new int[]{1,2}, new int[]{3,5}));
        graph.put(3, List.of());
        System.out.println("Dijkstra from 0: " + dijkstra(graph, 0, 4));

        TreeNode root = new TreeNode(1,
                new TreeNode(2, new TreeNode(4), new TreeNode(5)),
                new TreeNode(3, null, new TreeNode(6)));
        List<Integer> inorder = new ArrayList<>();
        inorder(root, inorder);
        System.out.println("Inorder traversal: " + inorder);

        System.out.println("Longest common substring: " + longestCommonSubstring("abcdef", "abxycdef"));
        System.out.println("Valid parentheses: " + validParentheses("({[]})"));
    }

    // ---- Tìm kiếm ----
    static int linearSearch(int[] a, int target) {
        for (int i = 0; i < a.length; i++) if (a[i] == target) return i;
        return -1;
    }

    static int binarySearch(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] == target) return mid;
            if (a[mid] < target) lo = mid + 1; else hi = mid - 1;
        }
        return -1;
    }

    // ---- Sắp xếp ----
    static void bubbleSort(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < a.length - 1 - i; j++) {
                if (a[j] > a[j + 1]) {
                    int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t; swapped = true;
                }
            }
            if (!swapped) break;
        }
    }

    static void mergeSort(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int mid = lo + (hi - lo) / 2;
        mergeSort(a, lo, mid);
        mergeSort(a, mid + 1, hi);
        merge(a, lo, mid, hi);
    }

    static void merge(int[] a, int lo, int mid, int hi) {
        int[] left = Arrays.copyOfRange(a, lo, mid + 1);
        int[] right = Arrays.copyOfRange(a, mid + 1, hi + 1);
        int i = 0, j = 0, k = lo;
        while (i < left.length && j < right.length) a[k++] = left[i] <= right[j] ? left[i++] : right[j++];
        while (i < left.length) a[k++] = left[i++];
        while (j < right.length) a[k++] = right[j++];
    }

    static void quickSort(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int pivot = partition(a, lo, hi);
        quickSort(a, lo, pivot - 1);
        quickSort(a, pivot + 1, hi);
    }

    static int partition(int[] a, int lo, int hi) {
        int pivot = a[hi], i = lo;
        for (int j = lo; j < hi; j++) {
            if (a[j] <= pivot) { int t = a[i]; a[i] = a[j]; a[j] = t; i++; }
        }
        int t = a[i]; a[i] = a[hi]; a[hi] = t;
        return i;
    }

    // ---- Mảng/chuỗi/cửa sổ trượt ----
    static int maxSubarraySum(int[] a) {
        int best = a[0], current = a[0];
        for (int i = 1; i < a.length; i++) {
            current = Math.max(a[i], current + a[i]);
            best = Math.max(best, current);
        }
        return best;
    }

    static int[] twoSum(int[] a, int target) {
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < a.length; i++) {
            int need = target - a[i];
            if (seen.containsKey(need)) return new int[]{seen.get(need), i};
            seen.put(a[i], i);
        }
        return new int[]{-1, -1};
    }

    static int maxWindowSum(int[] a, int k) {
        if (a.length < k) throw new IllegalArgumentException("k vượt độ dài mảng");
        int sum = 0;
        for (int i = 0; i < k; i++) sum += a[i];
        int best = sum;
        for (int i = k; i < a.length; i++) {
            sum += a[i] - a[i - k];
            best = Math.max(best, sum);
        }
        return best;
    }

    static int longestCommonSubstring(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];
        int best = 0;
        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                    best = Math.max(best, dp[i][j]);
                }
            }
        }
        return best;
    }

    static boolean validParentheses(String s) {
        Deque<Character> stack = new ArrayDeque<>();
        Map<Character, Character> pairs = Map.of(')', '(', ']', '[', '}', '{');
        for (char ch : s.toCharArray()) {
            if (!pairs.containsKey(ch)) stack.push(ch);
            else if (stack.isEmpty() || stack.pop() != pairs.get(ch)) return false;
        }
        return stack.isEmpty();
    }

    // ---- Đệ quy/chia để trị/quay lui ----
    static int gcd(int a, int b) { return b == 0 ? Math.abs(a) : gcd(b, a % b); }

    static int fibonacci(int n) {
        if (n < 0) throw new IllegalArgumentException("n không âm");
        int[] dp = new int[n + 1];
        if (n == 0) return 0;
        dp[1] = 1;
        for (int i = 2; i <= n; i++) dp[i] = dp[i - 1] + dp[i - 2];
        return dp[n];
    }

    static int climbStairs(int n) {
        if (n <= 1) return 1;
        int a = 1, b = 1;
        for (int i = 2; i <= n; i++) { int c = a + b; a = b; b = c; }
        return b;
    }

    static int coinChange(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, amount + 1);
        dp[0] = 0;
        for (int i = 1; i <= amount; i++) {
            for (int coin : coins) if (coin <= i) dp[i] = Math.min(dp[i], dp[i - coin] + 1);
        }
        return dp[amount] == amount + 1 ? -1 : dp[amount];
    }

    static List<List<String>> solveNQueens(int n) {
        List<List<String>> solutions = new ArrayList<>();
        char[][] board = new char[n][n];
        for (char[] row : board) Arrays.fill(row, '.');
        backtrackQueens(0, board, solutions);
        return solutions;
    }

    static void backtrackQueens(int row, char[][] board, List<List<String>> solutions) {
        int n = board.length;
        if (row == n) {
            List<String> result = new ArrayList<>();
            for (char[] r : board) result.add(new String(r));
            solutions.add(result);
            return;
        }
        for (int col = 0; col < n; col++) {
            if (isSafe(board, row, col)) {
                board[row][col] = 'Q';
                backtrackQueens(row + 1, board, solutions);
                board[row][col] = '.';
            }
        }
    }

    static boolean isSafe(char[][] board, int row, int col) {
        int n = board.length;
        for (int i = 0; i < row; i++) if (board[i][col] == 'Q') return false;
        for (int i = row - 1, j = col - 1; i >= 0 && j >= 0; i--, j--) if (board[i][j] == 'Q') return false;
        for (int i = row - 1, j = col + 1; i >= 0 && j < n; i--, j++) if (board[i][j] == 'Q') return false;
        return true;
    }

    // ---- Tham lam ----
    static List<Integer> coinGreedy(int[] coins, int amount) {
        int[] descending = coins.clone();
        Arrays.sort(descending);
        List<Integer> result = new ArrayList<>();
        for (int i = descending.length - 1; i >= 0 && amount > 0; i--) {
            while (amount >= descending[i]) { amount -= descending[i]; result.add(descending[i]); }
        }
        if (amount != 0) return List.of();
        return result;
    }

    // ---- Đồ thị: Dijkstra ----
    static Map<Integer, Integer> dijkstra(Map<Integer, List<int[]>> graph, int start, int nodeCount) {
        int[] dist = new int[nodeCount];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[start] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.offer(new int[]{0, start});
        while (!pq.isEmpty()) {
            int[] current = pq.poll();
            int cost = current[0], node = current[1];
            if (cost != dist[node]) continue;
            for (int[] edge : graph.getOrDefault(node, List.of())) {
                int next = edge[0], weight = edge[1], candidate = cost + weight;
                if (candidate < dist[next]) { dist[next] = candidate; pq.offer(new int[]{candidate, next}); }
            }
        }
        Map<Integer, Integer> result = new LinkedHashMap<>();
        for (int i = 0; i < nodeCount; i++) result.put(i, dist[i]);
        return result;
    }

    // ---- Cây nhị phân ----
    record TreeNode(int value, TreeNode left, TreeNode right) {
        TreeNode(int value) { this(value, null, null); }
    }

    static void inorder(TreeNode node, List<Integer> result) {
        if (node == null) return;
        inorder(node.left(), result);
        result.add(node.value());
        inorder(node.right(), result);
    }
}
