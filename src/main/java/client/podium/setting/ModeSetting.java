package client.podium.setting;

import java.util.Arrays;

public class ModeSetting<E extends Enum<E>> extends Setting<E> {
    private final E[] values;

    @SafeVarargs
    public ModeSetting(String name, E defaultValue, E... values) {
        this(name, "", defaultValue, values);
    }

    @SafeVarargs
    public ModeSetting(String name, String description, E defaultValue, E... values) {
        super(name, description, defaultValue);

        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Mode setting '" + name + "' requires at least one option");
        }

        this.values = values.clone();
        if (Arrays.stream(this.values).noneMatch(defaultValue::equals)) {
            throw new IllegalArgumentException(
                "Default value must be one of the options for mode setting '" + name + "'"
            );
        }
    }

    public E[] getValues() {
        return values.clone();
    }

    public void cycle() {
        int index = Arrays.asList(values).indexOf(value);
        setValue(values[(index + 1 + values.length) % values.length]);
    }

    @Override
    public String serialize() {
        return value.name();
    }

    @Override
    public void deserialize(String raw) {
        if (raw == null) {
            return;
        }
        for (E option : values) {
            if (option.name().equalsIgnoreCase(raw.trim())) {
                setValue(option);
                return;
            }
        }
    }
}
