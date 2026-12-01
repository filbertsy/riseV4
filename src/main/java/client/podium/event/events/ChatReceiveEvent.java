package client.podium.event.events;

import client.podium.event.CancellableEvent;
import net.minecraft.text.Text;

public class ChatReceiveEvent extends CancellableEvent {
    private final Text message;

    public ChatReceiveEvent(Text message) { this.message = message; }
    public Text getMessage()              { return message; }
}
