package mcp.mobius.waila.config.input;

import java.util.function.Consumer;
import java.util.function.Supplier;

import mcp.mobius.waila.Waila;
import mcp.mobius.waila.mixed.MWrappedKeyBind;
import mcp.mobius.waila.mixin.KeyMappingAccess;
import net.minecraft.client.option.KeyBinding;

public class WrappedKeyBind extends KeyBinding implements MWrappedKeyBind {

    public static final Category CATEGORY = Category.create(Waila.id("key"));
    private final Consumer<KeyBind> setter;

    public WrappedKeyBind(String desc, KeyBind defaultKey, Consumer<KeyBind> setter, Supplier<KeyBind> getter) {
        super(desc, defaultKey.key().getCode(), CATEGORY);
        this.setter = setter;
        setBoundKey(getter.get().key());
        KeyMappingAccess.wthit_all().remove(desc);
    }

    @Override
    public boolean equals(KeyBinding keyMapping) {
        return false;
    }

    @Override
    public void update() {
        setter.accept(KeyBind.of(boundKey));
    }

}
