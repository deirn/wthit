package mcp.mobius.waila.gui.screen;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import mcp.mobius.waila.mixin.TabNavigationBarAccess;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TabButtonWidget;
import net.minecraft.client.gui.tab.TabManager;
import net.minecraft.client.gui.widget.TabNavigationWidget;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public interface TabbedScreen {

    Supplier<TabNavigationWidget> TABS = () -> bar(
        new Tab<>(WailaConfigScreen.TITLE, WailaConfigScreen.class, WailaConfigScreen::new),
        new Tab<>(PluginToggleScreen.TITLE, PluginToggleScreen.class, PluginToggleScreen::new),
        new Tab<>(PluginConfigScreen.TITLE, PluginConfigScreen.class, PluginConfigScreen::new),
        new Tab<>(CreditsScreen.TITLE, CreditsScreen.class, CreditsScreen::new)
    );

    static TabNavigationWidget bar(Tab<?>... tabs) {
        return TabNavigationWidget
            .builder(new TabManager(t -> {}, t -> {}, t -> {
                var tab = ((Tab<?>) t);
                var client = MinecraftClient.getInstance();
                var parent = client.currentScreen;
                if (parent != null && parent.getClass() == tab.clazz) return;
                if (parent instanceof TabbedScreen tabbed) {
                    tabbed.changeTab(() -> client.setScreen(tab.ctor.apply(tabbed.getParent())));
                } else {
                    client.setScreen(tab.ctor.apply(parent));
                }
            }, t -> {}), tabs.length)
            .tabs(tabs)
            .build();
    }

    Screen getParent();

    default void changeTab(Runnable change) {
        change.run();
    }

    default void initBar(int width, Consumer<TabNavigationWidget> addRenderableWidget, Consumer<TabButtonWidget> setInitialFocus) {
        var clazz = this.getClass();
        var tabs = TABS.get();
        var currentTab = tabs.getTabs().stream()
            .map(it -> (Tab<?>) it)
            .filter(it -> it.clazz == clazz)
            .findFirst().orElse(null);

        tabs.setWidth(width);
        tabs.init();
        addRenderableWidget.accept(tabs);

        if (currentTab != null) {
            tabs.selectTab(tabs.getTabs().indexOf(currentTab), false);
            setInitialFocus.accept(((TabNavigationBarAccess) tabs).wthit_currentTabButton());
        }
    }

    record Tab<T extends Screen & TabbedScreen>(
            Text title,
            Class<T> clazz,
            Function<Screen, T> ctor
    ) implements net.minecraft.client.gui.tab.Tab {

        @Override
        public Text getTitle() {
            return title;
        }

        @Override
        public Text getNarratedHint() {
            return Text.empty();
        }

        @Override
        public void forEachChild(Consumer<ClickableWidget> consumer) {
        }

        @Override
        public void refreshGrid(ScreenRect screenRectangle) {
        }

    }

}
