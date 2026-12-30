package dev.gemberkoekje.skyseed.client;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.debugmenu.Canvas;
import dev.gemberkoekje.skyseed.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//? if >=26.1.2 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;*/
//?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

/** Draws on the player's screen. Every Minecraft version has its own names for the same few calls; they stay in here. */
public final class ScreenCanvas implements Canvas {
    //? if >=26.1.2 {
    /*private final GuiGraphicsExtractor graphics;

    public ScreenCanvas(GuiGraphicsExtractor graphics, Font font) {
        this.graphics = graphics;
        this.font = font;
    }*/
    //?} else {
    private final GuiGraphics graphics;

    public ScreenCanvas(GuiGraphics graphics, Font font) {
        this.graphics = graphics;
        this.font = font;
    }
    //?}
    private final Font font;

    @Override
    public int width(String text) {
        return font.width(text);
    }

    @Override
    public String start(String text, int width) {
        return font.plainSubstrByWidth(text, width);
    }

    @Override
    public List<String> lines(String text, int width) {
        return font.getSplitter().splitLines(text, width, Style.EMPTY).stream().map(FormattedText::getString).toList();
    }

    /** One pixel of the window less for every pixel of the interface: that stays sharp, and any other size gets blurry. */
    @Override
    public float smallScale() {
        final int gui = (int) Minecraft.getInstance().getWindow().getGuiScale();
        return gui < 3 ? 1 : (gui - 1f) / gui;
    }

    @Override
    public void fill(int x, int y, int width, int height, int color) {
        graphics.fill(x, y, x + width, y + height, color);
    }

    @Override
    public void text(String text, int x, int y, int color, boolean shadow) {
        //? if >=26.1.2 {
        /*graphics.text(font, text, x, y, color, shadow);*/
        //?} else {
        graphics.drawString(font, text, x, y, color, shadow);
        //?}
    }

    @Override
    public void icon(Id theme, int x, int y) {
        final ItemStack seed = new ItemStack(ModItems.seedOf(theme));
        //? if >=26.1.2 {
        /*graphics.item(seed, x, y);*/
        //?} else {
        graphics.renderItem(seed, x, y);
        //?}
    }

    @Override
    public void scaled(int x, int y, float scale, Runnable drawing) {
        //? if >=26.1.2 {
        /*graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        drawing.run();
        graphics.pose().popMatrix();*/
        //?} else {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1);
        drawing.run();
        graphics.pose().popPose();
        //?}
    }

    @Override
    public void inside(int x, int y, int width, int height, Runnable drawing) {
        graphics.enableScissor(x, y, x + width, y + height);
        drawing.run();
        graphics.disableScissor();
    }

    void tooltip(List<String> lines, int mouseX, int mouseY) {
        final List<Component> text = lines.stream().<Component>map(Component::literal).toList();
        //? if >=26.1.2 {
        /*graphics.setTooltipForNextFrame(font, text, Optional.empty(), mouseX, mouseY);*/
        //?} else {
        graphics.renderTooltip(font, text, Optional.empty(), mouseX, mouseY);
        //?}
    }
}
