package dev.gemberkoekje.skyseed.client;

import dev.gemberkoekje.skyseed.debugmenu.DebugChoice;
import dev.gemberkoekje.skyseed.debugmenu.DebugIslands;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenu;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenuView;
import dev.gemberkoekje.skyseed.debugmenu.DebugTexts;
import dev.gemberkoekje.skyseed.item.DebugSeedItem;
import dev.gemberkoekje.skyseed.network.ChooseDebugSeedPayload;
//? if >=26.1.2 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;*/
//?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
//? if >=26.1.2 {
/*import net.minecraft.client.input.MouseButtonEvent;*/
//?}
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.HolderLookup;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
//? if <26.1.2 {
import net.neoforged.neoforge.network.PacketDistributor;
//?}

import java.util.Optional;

/**
 * The screen of the debug seed's menu. {@link DebugMenu} knows what is chosen and {@link DebugMenuView} what that looks
 * like; this passes on the mouse and the keyboard, and tells the server what was chosen when the menu closes.
 */
public final class DebugSeedScreen extends Screen {
    private static final int LEFT = 0;

    private final DebugMenu menu;
    private final DebugMenuView view;
    private final DebugChoice before;
    private EditBox search;

    /** The menu for {@code seed}, with the biomes of this world. */
    public DebugSeedScreen(ItemStack seed, HolderLookup.Provider registries) {
        super(DebugTexts.text("title"));
        this.before = DebugSeedItem.choice(seed).orElse(DebugChoice.DEFAULT);
        this.menu = new DebugMenu(DebugIslands.all(DebugIslands.Surroundings.of(registries)), before);
        this.view = new DebugMenuView(menu, this::done);
    }

    @Override
    protected void init() {
        final DebugMenuView.Box box = view.searchBox();
        search = new EditBox(font, box.x(), box.y(), box.width(), box.height(), DebugTexts.text("search"));
        search.setMaxLength(60);
        search.setValue(menu.searchText());
        search.setResponder(text -> {
            if (!text.equals(menu.searchText())) {
                view.type(text);
            }
        });
        addRenderableWidget(search);
    }

    /** Typing always searches: there is nothing else to type in. */
    @Override
    protected void setInitialFocus() {
        setFocused(search);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        if (minecraft.player == null || !(minecraft.player.getMainHandItem().getItem() instanceof DebugSeedItem)) {
            minecraft.setScreen(null); // the seed is gone, so there is nothing to choose for
        }
    }

    /** Escape keeps what was changed. Without a change the seed stays as it was. */
    @Override
    public void onClose() {
        if (!menu.choice().equals(before)) {
            send();
        }
        super.onClose();
    }

    private void done() {
        send();
        super.onClose();
    }

    private void send() {
        final ChooseDebugSeedPayload choice = new ChooseDebugSeedPayload(menu.choice());
        //? if >=26.1.2 {
        /*net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(choice);*/
        //?} else {
        PacketDistributor.sendToServer(choice);
        //?}
    }

    private boolean clicked(double mouseX, double mouseY, int button) {
        if (button != LEFT) {
            return false;
        }
        if (view.grab(mouseX, mouseY)) {
            return true;
        }
        final Optional<Runnable> click = view.at(mouseX, mouseY);
        click.ifPresent(run -> {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            run.run();
            if (!search.getValue().equals(menu.searchText())) {
                search.setValue(menu.searchText());
            }
        });
        return click.isPresent();
    }

    //? if >=26.1.2 {
    /*@Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return clicked(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        return view.drag(event.y()) || super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        view.release();
        return super.mouseReleased(event);
    }*/
    //?} else {
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return clicked(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return view.drag(mouseY) || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        view.release();
        return super.mouseReleased(mouseX, mouseY, button);
    }
    //?}

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return view.scroll(mouseX, mouseY, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    //? if >=26.1.2 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractTransparentBackground(graphics);
        drawMenu(new ScreenCanvas(graphics, font), mouseX, mouseY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        drawOnTop(new ScreenCanvas(graphics, font), mouseX, mouseY);
    }*/
    //?} else {
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderTransparentBackground(graphics);
        drawMenu(new ScreenCanvas(graphics, font), mouseX, mouseY);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        drawOnTop(new ScreenCanvas(graphics, font), mouseX, mouseY);
    }
    //?}

    /** The menu is the background of this screen, because the game draws the search box over the background. */
    private void drawMenu(ScreenCanvas canvas, int mouseX, int mouseY) {
        view.draw(canvas, width, height, mouseX, mouseY);
        final DebugMenuView.Box box = view.searchBox();
        search.setX(box.x());
        search.setY(box.y());
        search.setWidth(box.width());
    }

    private void drawOnTop(ScreenCanvas canvas, int mouseX, int mouseY) {
        if (search.getValue().isEmpty()) {
            // The game hides its own hint as soon as the box can be typed in, and here it always can.
            canvas.text(canvas.start(menu.searchHint(), search.getWidth() - 18), search.getX() + 12, search.getY() + 6, 0xFF9A9A9A, false);
        }
        if (!view.tooltip().isEmpty()) {
            canvas.tooltip(view.tooltip(), mouseX, mouseY);
        }
    }
}
