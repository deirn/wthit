package mcp.mobius.waila.gui.screen;

import mcp.mobius.waila.buildconst.Tl;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

public abstract class TabbedConfigScreen extends ConfigScreen implements TabbedScreen {

    public TabbedConfigScreen(Screen parent, Text title, @Nullable Runnable saver, @Nullable Runnable canceller) {
        super(parent, title, saver, canceller);
    }

    public TabbedConfigScreen(Screen parent, Text title) {
        super(parent, title);
    }

    @Override
    public Screen getParent() {
        return parent;
    }

    @Override
    public void init() {
        initBar(width, this::addDrawableChild, this::setInitialFocus);
        super.init();
    }

    @Override
    public void changeTab(Runnable change) {
        if (!options.isChanged()) {
            change.run();
            return;
        }

        minecraft.setScreen(new ConfirmScreen(accept -> {
            if (accept) {
                if (options.save(false)) {
                    if (saver != null) saver.run();
                    change.run();
                } else {
                    minecraft.setScreen(this);
                }
            } else {
                change.run();
            }
        }, Text.translatable(Tl.Config.SAVE_PROMPT), ScreenTexts.EMPTY));
    }

}
