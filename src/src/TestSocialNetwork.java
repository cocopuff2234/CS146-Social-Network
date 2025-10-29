import java.util.*;

public class TestSocialNetwork {
    public static void main(String[] args) {
        Map<String, List<String>> followsGraph = new HashMap<>();
        followsGraph.put("Alice", Arrays.asList("Bob", "Charlie"));
        followsGraph.put("Bob", Arrays.asList("Alice", "David"));
        followsGraph.put("Charlie", Arrays.asList("Bob", "Erin"));
        followsGraph.put("David", Arrays.asList("Alice"));
        followsGraph.put("Erin", Collections.emptyList());
        followsGraph.put("Frank", Arrays.asList("George"));
        followsGraph.put("George", Arrays.asList("Frank"));

        SocialNetworkAnalyzer analyzer = new SocialNetworkAnalyzer(followsGraph);

        // Test findCliques()
        System.out.println("Cliques");
        List<Set<String>> cliques = analyzer.findCliques();
        for (Set<String> clique : cliques) {
            System.out.println(clique);
        }

        // getBroadcastReach()
        System.out.println("\nBroadcast Reach");
        System.out.println("Alice's reach: " + analyzer.getBroadcastReach("Alice"));
        System.out.println("Erin's reach: " + analyzer.getBroadcastReach("Erin"));
        System.out.println("Frank's reach: " + analyzer.getBroadcastReach("Frank"));

        // getUsersInInfluenceRange()
        System.out.println("\nInfluence Ranges");
        System.out.println("Users with 2 followers: " + analyzer.getUsersInInfluenceRange(2, 2));
        System.out.println("Users with 1 follower: " + analyzer.getUsersInInfluenceRange(1, 1));
        System.out.println("Users with 3–10 followers: " + analyzer.getUsersInInfluenceRange(3, 10));
    }
}
