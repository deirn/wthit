package mcp.mobius.waila.config.input;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.Objects;

import com.google.common.collect.MapMaker;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.MinecraftClient;
import org.jetbrains.annotations.Nullable;

public final class KeyBind {

    private static final Map<InputUtil.Key, KeyBind> INSTANCES = new MapMaker().weakValues().makeMap();

    public static final KeyBind UNKNOWN = of(InputUtil.UNKNOWN_KEY);

    private final InputUtil.Key key;

    private @Nullable Boolean pressed;
    private @Nullable Boolean wasPressed;
    private boolean held;

    private KeyBind(InputUtil.Key key) {
        this.key = key;
    }

    public static KeyBind of(InputUtil.Key key) {
        return INSTANCES.computeIfAbsent(key, KeyBind::new);
    }

    public static void tick() {
        for (var instance : INSTANCES.values()) {
            instance.wasPressed = instance.pressed;
            instance.pressed = null;
        }
    }

    public boolean isDown() {
        if (pressed == null) {
            pressed = key.getCode() != InputUtil.UNKNOWN_KEY.getCode()
                && InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow(), key.getCode());

            if (!pressed) {
                held = false;
            } else {
                held = wasPressed == Boolean.TRUE;
            }
        }

        return pressed;
    }

    public boolean isPressed() {
        isDown();
        return pressed == Boolean.TRUE && !held;
    }

    public InputUtil.Key key() {
        return key;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        var bind = (KeyBind) o;
        return Objects.equals(key, bind.key);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(key);
    }

    @Override
    public String toString() {
        return key.getTranslationKey();
    }

    public static class Adapter implements JsonSerializer<KeyBind>, JsonDeserializer<KeyBind> {

        @Override
        public KeyBind deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            try {
                return of(InputUtil.fromTranslationKey(json.getAsString()));
            } catch (IllegalArgumentException e) {
                return UNKNOWN;
            }
        }

        @Override
        public JsonElement serialize(KeyBind src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.key.getTranslationKey());
        }

    }

}
