import java.util.*;

public class StakeNormalizationSimulator {

    public static void main(String[] args) {
        // --- Step 1: Define entities and their stakes ---
        Map<String, Integer> stakes = new LinkedHashMap<>();
        stakes.put("A_Whale", 3200);
        stakes.put("B", 1600);
        stakes.put("C", 800);
        stakes.put("D", 400);
        stakes.put("E", 200);

        int totalBlocks = 100000;
        int cap = 1600; // stake cap for normalization

        // --- Step 2: Simulate without normalization ---
        System.out.println("Simulation WITHOUT normalization:");
        Map<String, Integer> resultWithoutCap = simulate(stakes, totalBlocks);
        printResults(resultWithoutCap, totalBlocks);

        // --- Step 3: Apply stake normalization ---
        Map<String, Integer> cappedStakes = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : stakes.entrySet()) {
            cappedStakes.put(entry.getKey(), Math.min(entry.getValue(), cap));
        }

        // --- Step 4: Simulate with normalization ---
        System.out.println("\nSimulation WITH normalization (Cap = " + cap + " ETH):");
        Map<String, Integer> resultWithCap = simulate(cappedStakes, totalBlocks);
        printResults(resultWithCap, totalBlocks);
    }

    // --- Simulation function ---
    public static Map<String, Integer> simulate(Map<String, Integer> stakes, int totalBlocks) {
        Map<String, Integer> blockCount = new LinkedHashMap<>();
        for (String entity : stakes.keySet()) {
            blockCount.put(entity, 0);
        }

        // Prepare cumulative probabilities for weighted random selection
        List<String> entities = new ArrayList<>(stakes.keySet());
        List<Double> cumulativeProb = new ArrayList<>();
        double totalStake = stakes.values().stream().mapToDouble(i -> i).sum();
        double cumSum = 0;
        for (String e : entities) {
            cumSum += stakes.get(e) / totalStake;
            cumulativeProb.add(cumSum);
        }

        Random rand = new Random();

        for (int i = 0; i < totalBlocks; i++) {
            double r = rand.nextDouble();
            for (int j = 0; j < cumulativeProb.size(); j++) {
                if (r <= cumulativeProb.get(j)) {
                    String winner = entities.get(j);
                    blockCount.put(winner, blockCount.get(winner) + 1);
                    break;
                }
            }
        }

        return blockCount;
    }

    // --- Print results as % of blocks ---
    public static void printResults(Map<String, Integer> result, int totalBlocks) {
        for (Map.Entry<String, Integer> entry : result.entrySet()) {
            double percent = entry.getValue() * 100.0 / totalBlocks;
            System.out.printf("%s: %d blocks (%.2f%%)\n", entry.getKey(), entry.getValue(), percent);
        }
    }
}
