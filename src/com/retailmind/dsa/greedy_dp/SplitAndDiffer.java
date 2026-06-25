package com.retailmind.dsa.greedy_dp;

import java.io.*;
import java.util.*;

/**
 * Split And Differ
 * 
 * Problem: Given an array A of length N, find an array B of length at most 3N, 
 * containing positive integers, such that:
 * 1. No two adjacent elements of B are equal.
 * 2. B can be partitioned into N contiguous subarrays where the sum of the i-th subarray is A[i].
 * 
 * Approach:
 * We use Dynamic Programming with backtracking. 
 * For each A[i], we generate candidate partitions of size 1, 2, or 3.
 * We represent the DP state as a State class that holds the last value of the partition,
 * a pointer to the previous state (for backtracking), and the partition structure itself.
 * 
 * Since the sum of N over all test cases is <= 2 * 10^5, this DP is highly optimized:
 * - The number of reachable states at each index i is at most 7.
 * - The transition time is O(1) with a tiny constant factor.
 * - Overall time and space complexity are O(N).
 */
public class SplitAndDiffer {

    public static class State {
        public int lastVal;
        public State prevState;
        public int[] partition;

        public State(int lastVal, State prevState, int[] partition) {
            this.lastVal = lastVal;
            this.prevState = prevState;
            this.partition = partition;
        }
    }

    /**
     * Solves the partition problem for a given array.
     * Returns the merged B array if a solution is found, or null if no solution exists.
     */
    public static List<Integer> partitionArray(int[] A) {
        int n = A.length;
        if (n == 0) return new ArrayList<>();

        // Fast impossibility checks for consecutive identical 1s or 2s
        for (int i = 0; i < n - 1; i++) {
            if ((A[i] == 1 && A[i + 1] == 1) || (A[i] == 2 && A[i + 1] == 2)) {
                return null;
            }
        }

        // dp[i] stores the reachable states after processing the first i elements of A
        List<State>[] dp = new ArrayList[n + 1];
        for (int i = 0; i <= n; i++) {
            dp[i] = new ArrayList<>();
        }

        // Base case: before processing any elements, we start with a dummy state
        dp[0].add(new State(0, null, null));

        for (int i = 1; i <= n; i++) {
            int val = A[i - 1];
            List<int[]> candidates = getCandidates(val);
            List<State> prevStates = dp[i - 1];
            List<State> currStates = dp[i];

            for (int[] part : candidates) {
                int first = part[0];
                int last = part[part.length - 1];

                for (State prev : prevStates) {
                    // Make sure the last element of the previous part does not match 
                    // the first element of the current part
                    if (prev.lastVal != first) {
                        // Check if we already have a state with the same last value
                        boolean exists = false;
                        for (State s : currStates) {
                            if (s.lastVal == last) {
                                exists = true;
                                break;
                            }
                        }
                        if (!exists) {
                            currStates.add(new State(last, prev, part));
                        }
                        // We found a valid transition for this candidate partition,
                        // no need to search other previous states for this candidate.
                        break;
                    }
                }
            }

            // If we can't reach any valid state at this step, no solution is possible
            if (currStates.isEmpty()) {
                return null;
            }
        }

        // Reconstruct the array B from the final states
        List<State> finalStates = dp[n];
        if (finalStates.isEmpty()) {
            return null;
        }

        // Pick the first valid final state
        State curr = finalStates.get(0);
        List<int[]> parts = new ArrayList<>();
        while (curr != null && curr.partition != null) {
            parts.add(curr.partition);
            curr = curr.prevState;
        }

        // Flatten the partitions (reversing because we backtracked from the end)
        List<Integer> result = new ArrayList<>();
        for (int i = parts.size() - 1; i >= 0; i--) {
            int[] part = parts.get(i);
            for (int x : part) {
                result.add(x);
            }
        }

        return result;
    }

    /**
     * Generates a small but sufficient set of candidate partitions for value V.
     * All partitions sum to V, are of size <= 3, and have no adjacent duplicate values.
     */
    public static List<int[]> getCandidates(int V) {
        List<int[]> candidates = new ArrayList<>();
        
        // 1. Partition of size 1: [V]
        candidates.add(new int[]{V});
        
        // 2. Partitions of size 2: [f, l] where f + l = V
        // Try starting with 1, 2, 3
        for (int f = 1; f <= 3; f++) {
            int l = V - f;
            if (l >= 1 && f != l) {
                candidates.add(new int[]{f, l});
            }
        }
        // Try ending with 1, 2, 3 (avoid duplicates)
        for (int l = 1; l <= 3; l++) {
            int f = V - l;
            if (f >= 1 && f != l) {
                if (f > 3) { // If f <= 3, it was already handled by the loop above
                    candidates.add(new int[]{f, l});
                }
            }
        }
        
        // 3. Partitions of size 3: [f, m, l] where f + m + l = V
        // Try combinations where both start and end are from {1, 2, 3}
        for (int f = 1; f <= 3; f++) {
            for (int l = 1; l <= 3; l++) {
                int m = V - f - l;
                if (m >= 1 && f != m && m != l) {
                    candidates.add(new int[]{f, m, l});
                }
            }
        }
        
        return candidates;
    }

    public static void main(String[] args) throws IOException {
        FastScanner in = new FastScanner(System.in);
        FastWriter out = new FastWriter(System.out);

        int t = 1;
        try {
            t = in.nextInt();
        } catch (Exception e) {
            // In case of single testcase input with no leading T
            return;
        }

        while (t-- > 0) {
            int n = in.nextInt();
            int[] A = new int[n];
            for (int i = 0; i < n; i++) {
                A[i] = in.nextInt();
            }

            List<Integer> B = partitionArray(A);
            if (B == null) {
                out.println("-1");
            } else {
                out.println(B.size());
                for (int i = 0; i < B.size(); i++) {
                    if (i > 0) out.print(" ");
                    out.print(B.get(i));
                }
                out.println();
            }
        }
        out.flush();
    }

    // Fast I/O Classes for Competitive Programming
    public static class FastScanner {
        private final InputStream stream;
        private final byte[] buffer = new byte[1024];
        private int head = 0;
        private int tail = 0;

        public FastScanner(InputStream stream) {
            this.stream = stream;
        }

        private int read() {
            if (head >= tail) {
                head = 0;
                try {
                    tail = stream.read(buffer, 0, buffer.length);
                } catch (IOException e) {
                    throw new InputMismatchException();
                }
                if (tail <= 0) return -1;
            }
            return buffer[head++];
        }

        public int nextInt() {
            int c = read();
            while (c <= 32) {
                if (c == -1) throw new NoSuchElementException();
                c = read();
            }
            int sign = 1;
            if (c == '-') {
                sign = -1;
                c = read();
            }
            int res = 0;
            do {
                if (c < '0' || c > '9') throw new InputMismatchException();
                res = res * 10 + c - '0';
                c = read();
            } while (c > 32);
            return res * sign;
        }
    }

    public static class FastWriter {
        private final BufferedWriter writer;

        public FastWriter(OutputStream stream) {
            this.writer = new BufferedWriter(new OutputStreamWriter(stream));
        }

        public void print(Object o) throws IOException {
            writer.write(o.toString());
        }

        public void println(Object o) throws IOException {
            writer.write(o.toString());
            writer.newLine();
        }

        public void println() throws IOException {
            writer.newLine();
        }

        public void flush() throws IOException {
            writer.flush();
        }
    }
}
