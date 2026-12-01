package client.podium.module.modules.combat;

import client.podium.module.Category;
import client.podium.module.Module;

/**
 * Backtrack is intentionally disabled.
 *
 * Incoming packet events are read-only observations; delaying or replaying
 * entity updates from the network callback is not supported.
 */
public final class Backtrack extends Module {

    public Backtrack() {
        super(
            "Backtrack",
            "Unavailable: incoming packet events are read-only",
            Category.COMBAT
        );
    }
}
