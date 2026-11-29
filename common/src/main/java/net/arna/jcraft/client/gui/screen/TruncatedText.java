package net.arna.jcraft.client.gui.screen;

import lombok.NonNull;
import lombok.Setter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public class TruncatedText extends ObjectSelectionList.Entry<TruncatedText> {

    @Setter
    protected @NonNull Component text;
    protected final Font font;
    @Setter
    protected int color;
    protected final int width;

    protected int tick;

    public TruncatedText(final @NonNull Component text, final Font font, final int color, final int width) {
        this.text = text;
        this.font = font;
        this.color = color;
        this.width = width;
    }

    public TruncatedText(final @NonNull Component text, final Font font, final int width) {
        this(text, font, 16777215, width);
    }

    public void tick() {
        tick++;
    }

    @NonNull
    @Override
    public Component getNarration() {
        return Component.empty();
    }

    @Override
    public void render(final @NonNull GuiGraphics guiGraphics, final int index, final int top, final int left, final int width, final int height, final int mouseX, final int mouseY, final boolean hovering, final float partialTick) {
        final FormattedCharSequence sequence = text.getVisualOrderText();
        int fontWidth = font.width(sequence);
        int offset = tick % (fontWidth + 20) - 20;
        if (offset < 0 || fontWidth <= width) {
            offset = 0;
        }
        else if (offset > fontWidth - width + 1) {
            offset = fontWidth - width + 1;
        }
        guiGraphics.drawString(font, sequence, left - offset, top, color);
    }

}
