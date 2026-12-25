package com.aicraftcreator.client;

import com.aicraftcreator.menu.AICraftingMenu;
import com.aicraftcreator.network.GenerateItemPacket;
import com.aicraftcreator.network.ModNetwork;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

public class AICraftingScreen extends AbstractContainerScreen<AICraftingMenu> {
    private static final int CYAN = 0xFF46DCFF;
    private static final int PURPLE = 0xFF8040DC;
    private static final int TEXT = 0xFFE8E6FF;
    private static final int MUTED = 0xFF8F8BB8;

    private EditBox prompt;
    private Component status = text("status.ready");
    private Button generateButton;
    private JsonObject design;
    private boolean waiting;
    private int waitedTicks;

    public AICraftingScreen(AICraftingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 256;
        imageHeight = 200;
    }

    private static Component text(String key) {
        return Component.translatable("gui.aicraftcreator." + key);
    }

    @Override
    protected void init() {
        super.init();
        prompt = new EditBox(font, leftPos + 8, topPos + 22, 170, 18, text("prompt"));
        prompt.setMaxLength(200);
        prompt.setHint(text("prompt"));
        addRenderableWidget(prompt);
        setInitialFocus(prompt);

        generateButton = addRenderableWidget(Button.builder(text("generate"), button -> generate())
                .bounds(leftPos + 182, topPos + 21, 66, 20).build());
        generateButton.active = !waiting;

        // Enabled in stage 5, when there is a validated recipe to craft
        Button craft = Button.builder(text("craft"), button -> {})
                .bounds(leftPos + 182, topPos + 174, 66, 20).build();
        craft.active = false;
        addRenderableWidget(craft);
    }

    private void generate() {
        if (waiting) return;
        if (prompt.getValue().isBlank()) {
            status = text("status.empty");
            return;
        }
        waiting = true;
        waitedTicks = 0;
        generateButton.active = false;
        status = text("status.generating");
        ModNetwork.sendToServer(new GenerateItemPacket(menu.containerId, prompt.getValue()));
    }

    void showResult(boolean success, String payload) {
        waiting = false;
        generateButton.active = true;
        if (success) {
            design = JsonParser.parseString(payload).getAsJsonObject();
            status = text("status.done");
        } else {
            status = text("error." + payload);
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (waiting && ++waitedTicks % 20 == 0) {
            status = Component.literal("Generating... " + waitedTicks / 20 + "s");
        }
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        String value = prompt.getValue();
        super.resize(minecraft, width, height);
        prompt.setValue(value);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (prompt.isFocused() && key != GLFW.GLFW_KEY_ESCAPE && key != GLFW.GLFW_KEY_TAB) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                generate();
            } else {
                prompt.keyPressed(key, scanCode, modifiers);
            }
            return true; // keep the inventory key from closing the screen while typing
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    private void panel(GuiGraphics g, int x, int y, int w, int h, int border) {
        g.fill(leftPos + x, topPos + y, leftPos + x + w, topPos + y + h, border);
        g.fill(leftPos + x + 1, topPos + y + 1, leftPos + x + w - 1, topPos + y + h - 1, 0xF0100E26);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        panel(g, 0, 0, imageWidth, imageHeight, PURPLE);
        panel(g, 8, 58, 170, 136, CYAN);    // result
        panel(g, 16, 66, 36, 36, PURPLE);   // item picture
        panel(g, 182, 58, 66, 112, PURPLE); // history
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 8, 8, CYAN, false);
        g.drawString(font, status, 8, 46, MUTED, false);
        g.drawString(font, "?", 31, 80, MUTED, false);
        if (design == null) {
            g.drawString(font, text("no_item"), 58, 72, TEXT, false);
        } else {
            drawDesign(g);
        }
        g.drawString(font, text("history"), 188, 64, TEXT, false);
        g.drawString(font, text("history.empty"), 188, 80, MUTED, false);
    }

    private String field(String key) {
        return design.get(key).getAsString();
    }

    private void line(GuiGraphics g, String value, int x, int y, int width, int color) {
        g.drawString(font, font.plainSubstrByWidth(value, width), x, y, color, false);
    }

    private void drawDesign(GuiGraphics g) {
        line(g, field("name"), 58, 68, 116, CYAN);
        line(g, field("rarity"), 58, 80, 116, PURPLE);
        line(g, field("category"), 58, 92, 116, MUTED);
        String stats = "DMG " + field("damage") + "  SPD " + field("attack_speed")
                + "  DUR " + field("durability");
        line(g, stats, 16, 108, 156, TEXT);
        g.drawString(font, text("materials"), 16, 124, MUTED, false);
        int y = 136;
        for (JsonElement element : design.getAsJsonArray("recipe")) {
            JsonObject entry = element.getAsJsonObject();
            String name = BuiltInRegistries.ITEM.get(ResourceLocation.parse(entry.get("item").getAsString()))
                    .getDescription().getString();
            line(g, entry.get("count").getAsInt() + " x " + name, 16, y, 156, TEXT);
            y += 11;
        }
    }

    /** Hovering over the item box shows the description and abilities. */
    private void renderDetails(GuiGraphics g, int mouseX, int mouseY) {
        if (design == null || !isHovering(16, 66, 36, 36, mouseX, mouseY)) return;
        List<net.minecraft.util.FormattedCharSequence> lines = new ArrayList<>(
                font.split(Component.literal(field("description")), 180));
        for (JsonElement element : design.getAsJsonArray("abilities")) {
            JsonObject ability = element.getAsJsonObject();
            lines.addAll(font.split(Component.literal(ability.get("type").getAsString() + ": "
                    + ability.get("description").getAsString()), 180));
        }
        g.renderTooltip(font, lines, mouseX, mouseY);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        renderDetails(g, mouseX, mouseY);
    }
}
