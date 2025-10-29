import java.util.*;

public class SocialNetworkAnalyzer {
    /**
     * Constructor for the SocialNetworkAnalyzer. It takes the network data
     * and builds the internal graph representation.
     * @param followsGraph A map where the key is a user ID and the value is a list
     * of user IDs that the key user follows.
     */

    private Map<String, List<String>> following;
    private Map<String, List<String>> followers;
    private Map<String, Integer> amountOfFollowers;
    private BSTNode bstRoot;

    public SocialNetworkAnalyzer(Map<String, List<String>> followsGraph) {
        // First initialize the maps
        this.following = new HashMap<>();
        this.followers = new HashMap<>();
        this.amountOfFollowers = new HashMap<>();

        // Ensure users exist, put if absent
        for (String user : followsGraph.keySet()) {
            this.following.putIfAbsent(user, new ArrayList<>());
            this.followers.putIfAbsent(user, new ArrayList<>());
            this.amountOfFollowers.putIfAbsent(user, 0);
        }

        // Build forward and reverse graphs
        for (String user : followsGraph.keySet()) {
            List<String> followedUsers = followsGraph.get(user);
            for (String followed : followedUsers) {
                // adding edge
                this.following.get(user).add(followed);

                // reverse edge
                this.followers.putIfAbsent(followed, new ArrayList<>());
                this.followers.get(followed).add(user);

                // increment amountOfFollowers
                this.amountOfFollowers.put(followed, this.amountOfFollowers.getOrDefault(followed, 0) + 1);

                // make sure user exists if they do not follow anyone
                this.following.putIfAbsent(followed, new ArrayList<>());
            }
        }

        // build bst
        for (String user : this.amountOfFollowers.keySet()) {
            int followerCount = this.amountOfFollowers.get(user);
            this.bstRoot = insertIntoBST(this.bstRoot, followerCount, user);
        }
    }

    /**
     * Finds all the cliques in the social network.
     * A clique is a group of 2 or more users who are all mutually connected.
     * @return A list of sets, where each set represents a clique of user IDs.
     */
    public List<Set<String>> findCliques() {
        List<Set<String>> cliques = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Stack<String> stack = new Stack<>();

        // find finish order
        for (String user : following.keySet()) {
            if (!visited.contains(user)) {
                fillOrder(user, visited, stack);
            }
        }

        // find SCCs
        visited.clear();
        while (!stack.isEmpty()) {
            String user = stack.pop();
            if (!visited.contains(user)) {
                Set<String> component = new HashSet<>();
                dfsOnReverse(user, visited, component);

                // Only include groups of size 2 or more
                if (component.size() >= 2) {
                    cliques.add(component);
                }
            }
        }
        return cliques;
    }

    // DFS for fillOrder
    private void fillOrder(String user, Set<String> visited, Stack<String> stack) {
        visited.add(user);
        for (String next : following.getOrDefault(user, new ArrayList<>())) {
            if (!visited.contains(next)) {
                fillOrder(next, visited, stack);
            }
        }
        stack.push(user);
    }

    // DFS for SCCs
    private void dfsOnReverse(String user, Set<String> visited, Set<String> component) {
        visited.add(user);
        component.add(user);
        for (String next : followers.getOrDefault(user, new ArrayList<>())) {
            if (!visited.contains(next)) {
                dfsOnReverse(next, visited, component);
            }
        }
    }

    /**
     * Calculates the "broadcast reach" of a user's post.
     * This includes all users who follow the given user, directly or indirectly.
     * @param userId The ID of the user whose post reach is being calculated.
     * @return A set of user IDs representing the total audience.
     */
    public Set<String> getBroadcastReach(String userId) {
        Set<String> reached = new HashSet<>();
        Stack<String> stack = new Stack<>();
        stack.push(userId);

        //  DFS on followers
        while (!stack.isEmpty()) {
            String current = stack.pop();
            if (!reached.contains(current)) {
                reached.add(current);
                for (String follower : followers.getOrDefault(current, new ArrayList<>())) {
                    stack.push(follower);
                }
            }
        }
        return reached;
    }

    /**
     * Finds all users whose follower count is within a specified range.
     * @param minFollowers The minimum follower count (inclusive).
     * @param maxFollowers The maximum follower count (inclusive).
     * @return A sorted list of user IDs that fall within the influence range.
     */
    public List<String> getUsersInInfluenceRange(int minFollowers, int maxFollowers) {
        List<String> result = new ArrayList<>();
        inOrderRange(bstRoot, minFollowers, maxFollowers, result);
        Collections.sort(result);
        return result;
    }

    // traverse BST, max & min
    private void inOrderRange(BSTNode node, int min, int max, List<String> result) {
        if (node == null) return;

        if (node.followers > min) {
            inOrderRange(node.left, min, max, result);
        }

        if (node.followers >= min && node.followers <= max) {
            result.addAll(node.users);
        }

        if (node.followers < max) {
            inOrderRange(node.right, min, max, result);
        }
    }

    // BSTNode & Inserting
    private static class BSTNode {
        int followers;
        List<String> users;
        BSTNode left, right;

        BSTNode(int followers, String user) {
            this.followers = followers;
            this.users = new ArrayList<>();
            this.users.add(user);
        }
    }

    private BSTNode insertIntoBST(BSTNode root, int followers, String user) {
        if (root == null) return new BSTNode(followers, user);

        if (followers < root.followers) {
            root.left = insertIntoBST(root.left, followers, user);
        } else if (followers > root.followers) {
            root.right = insertIntoBST(root.right, followers, user);
        } else {
            root.users.add(user);
        }
        return root;
    }
}
