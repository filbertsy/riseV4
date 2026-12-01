package client.podium.setting;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class Setting<T> {
    protected final String name;
    protected final String description;
    protected T value;
    private final List<Consumer<T>> listeners = new ArrayList<>();
    private boolean visible = true;

    protected Setting(String name, String description, T defaultValue) {
        this.name        = name;
        this.description = description;
        this.value       = defaultValue;
    }

    public String getName()        { return name; }
    public String getDescription() { return description; }
    public T      getValue()       { return value; }
    public boolean isVisible()     { return visible; }
    public void   setVisible(boolean v) { this.visible = v; }

    public void setValue(T value) {
        this.value = value;
        listeners.forEach(l -> l.accept(value));
    }

    public void addListener(Consumer<T> listener) { listeners.add(listener); }

    public abstract String serialize();
    public abstract void   deserialize(String raw);
}
