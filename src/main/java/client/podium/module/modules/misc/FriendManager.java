package client.podium.module.modules.misc;

import client.podium.module.Category;
import client.podium.module.Module;

import java.util.ArrayList;
import java.util.List;

public class FriendManager extends Module {
    private final List<String> friends = new ArrayList<>();

    public FriendManager() {
        super("Friend Manager", "Maintains a friend list to exclude from combat modules", Category.MISC);
    }

    public void addFriend(String name) {
        if (name != null && !name.isBlank() && !isFriend(name)) friends.add(name);
    }

    public void removeFriend(String name) {
        if (name != null) friends.removeIf(friend -> friend.equalsIgnoreCase(name));
    }

    public boolean isFriend(String name) {
        return name != null && friends.stream().anyMatch(friend -> friend.equalsIgnoreCase(name));
    }

    public List<String> getFriends() {
        return friends;
    }
}
