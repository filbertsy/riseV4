package client.podium.setting;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MultiSetting<E extends Enum<E>> extends Setting<Set<E>> {
    private final E[] allValues;

    @SafeVarargs
    public MultiSetting(String name, E[] allValues, E... selected) {
        super(name, "", new HashSet<>(Arrays.asList(selected)));
        this.allValues = allValues;
    }

    public E[] getAllValues() { return allValues; }

    public boolean isSelected(E e)  { return value.contains(e); }
    public void    toggle(E e)       { if (!value.remove(e)) value.add(e); }

    @Override
    public String serialize() {
        StringBuilder sb = new StringBuilder();
        for (E e : value) { if (sb.length() > 0) sb.append(','); sb.append(e.name()); }
        return sb.toString();
    }

    @Override
    public void deserialize(String raw) {
        value.clear();
        for (String s : raw.split(",")) {
            for (E e : allValues) {
                if (e.name().equalsIgnoreCase(s.trim())) { value.add(e); break; }
            }
        }
    }
}
