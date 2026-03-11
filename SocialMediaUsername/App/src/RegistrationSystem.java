import java.util.*;
import java.util.concurrent.*;

public class RegistrationSystem {
    // Thread-safe maps for high concurrency
    private final Map<String, Long> userRegistry = new ConcurrentHashMap<>();
    private final Map<String, Integer> popularityMap = new ConcurrentHashMap<>();

    public boolean checkAvailability(String username) {
        String normalized = username.toLowerCase();
        // Atomic increment for popularity
        popularityMap.merge(normalized, 1, Integer::sum);
        return !userRegistry.containsKey(normalized);
    }

    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        int suffix = 1;
        String base = username.toLowerCase();

        while (suggestions.size() < 3) {
            String[] variations = {base + suffix, base + "_" + suffix, "the_" + base};
            for (String v : variations) {
                if (!userRegistry.containsKey(v) && suggestions.size() < 3 && !suggestions.contains(v)) {
                    suggestions.add(v);
                }
            }
            suffix++;
        }
        return suggestions;
    }

    public String getMostAttempted() {
        if (popularityMap.isEmpty()) return "None";
        return Collections.max(popularityMap.entrySet(), Map.Entry.comparingByValue()).getKey();
    }

    public void registerUser(String username, long id) {
        userRegistry.put(username.toLowerCase(), id);
    }

    public static void main(String[] args) {
        RegistrationSystem sys = new RegistrationSystem();
        Scanner scanner = new Scanner(System.in);

        // Pre-fill with one user for testing
        sys.registerUser("john_doe", 101L);

        System.out.println("--- Username Availability System ---");
        System.out.println("Commands: 'check [name]', 'top', or 'exit'");

        while (true) {
            System.out.print("\n> ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit")) break;

            if (input.equalsIgnoreCase("top")) {
                System.out.println("Most attempted: " + sys.getMostAttempted());
                continue;
            }

            if (input.startsWith("check ")) {
                String name = input.substring(6).trim();
                if (sys.checkAvailability(name)) {
                    System.out.println("SUCCESS: '" + name + "' is available!");
                } else {
                    System.out.println("TAKEN: '" + name + "' is already in use.");
                    System.out.println("Try these instead: " + sys.suggestAlternatives(name));
                }
            } else {
                System.out.println("Invalid command. Use 'check <name>'");
            }
        }
        scanner.close();
    }
}