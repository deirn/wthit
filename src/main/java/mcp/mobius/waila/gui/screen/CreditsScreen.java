package mcp.mobius.waila.gui.screen;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import mcp.mobius.waila.Waila;
import mcp.mobius.waila.buildconst.Tl;
import net.minecraft.util.Formatting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.text.MutableText;
import org.jetbrains.annotations.NotNull;

import static mcp.mobius.waila.util.DisplayUtil.createButton;

public class CreditsScreen extends YesIAmSureTheClientInstanceIsPresentByTheTimeIUseItScreen implements TabbedScreen {

    public static final Text TITLE = Text.translatable(Tl.Gui.CREDITS);
    private final Screen parent;

    protected CreditsScreen(Screen parent) {
        super(TITLE);

        this.parent = parent;
    }

    @Override
    public Screen getParent() {
        return parent;
    }

    @Override
    protected void init() {
        super.init();
        initBar(width, this::addDrawableChild, this::setInitialFocus);

        try {
            var credits = new Gson().fromJson(minecraft.getResourceManager().getResource(Waila.id("credits.json")).orElseThrow().getReader(), CreditMap.class);
            var listWidget = new ListWidget(minecraft, width, height - 56, 24, minecraft.textRenderer.fontHeight + 6);

            credits.forEach((key, category) -> {
                listWidget.addEntry(new CreditLine(1, List.of(Text.translatable(Tl.Gui.CREDITS + "." + key).formatted(Formatting.GRAY))));

                for (var chunk : Lists.partition(category.values.stream().map(Text::literal).toList(), category.width)) {
                    listWidget.addEntry(new CreditLine(category.width, chunk));
                }

                listWidget.addEntry(new CreditLine(1, List.of()));
            });

            listWidget.init();
            addDrawableChild(listWidget);
        } catch (IOException e) {
            e.printStackTrace();
        }

        addDrawableChild(createButton(width / 2 - 50, height - 25, 100, 20, ScreenTexts.DONE, w -> close()));
    }

    @Override
    public void close() {
        minecraft.setScreen(parent);
    }

    private static class CreditMap extends LinkedHashMap<String, CreditCategory> {

    }

    private static class CreditCategory {

        int width = 0;
        List<String> values = List.of();

    }

    private class ListWidget extends ElementListWidget<CreditLine> {

        private ListWidget(MinecraftClient client, int width, int height, int top, int itemHeight) {
            super(client, width, height, top, itemHeight);
        }

        private void init() {
            var totalHeight = (children().size() - 1) * itemHeight;
            if (totalHeight < height) {
                addEntryToTop(new CreditLine(1, List.of()), (height - totalHeight) / 2 - getY());
            }
        }

        @Override
        protected int addEntry(CreditLine entry) {
            return super.addEntry(entry);
        }

        @Override
        public int getRowWidth() {
            return Math.min(width - 20, 360);
        }

        @Override
        protected int getScrollbarX() {
            return client.getWindow().getScaledWidth() - 5;
        }

        @Override
        protected void drawHeaderAndFooterSeparators(DrawContext ctx) {
            var texture = this.client.world == null ? Screen.FOOTER_SEPARATOR_TEXTURE : Screen.INWORLD_FOOTER_SEPARATOR_TEXTURE;
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, texture, this.getX(), this.getBottom(), 0.0F, 0.0F, this.getWidth(), 2, 32, 2);
        }

    }

    private class CreditLine extends ElementListWidget.Entry<CreditLine> {

        private final int column;
        private final List<MutableText> components;

        private CreditLine(int column, List<MutableText> components) {
            this.column = column;
            this.components = components;
        }

        @Override
        public @NotNull List<? extends Selectable> selectableChildren() {
            return Collections.emptyList();
        }

        @Override
        public @NotNull List<? extends Element> children() {
            return Collections.emptyList();
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, boolean hovered, float delta) {
            if (components.isEmpty()) return;

            var rowLeft = getX();
            var rowTop = getY();
            var columnWidth = getWidth() / column;

            for (var i = 0; i < components.size(); i++) {
                var component = components.get(i);
                ctx.drawCenteredTextWithShadow(minecraft.textRenderer, component, rowLeft + (columnWidth * i) + (columnWidth / 2), rowTop + 3, 0xFFFFFFFF);
            }
        }

    }

}
