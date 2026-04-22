package io.github.damege.ae2cts.gui.config;

import io.github.damege.ae2cts.AE2CTS;
import io.github.damege.ae2cts.api.CraftingToastSound;
import io.github.damege.ae2cts.client.sound.SoundUtils;
import io.github.damege.ae2cts.core.PersistentConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class CraftingSoundConfigScreen extends Screen {
    private final Screen parent;
    private EditBox customPathBox;
    private Button playButton;
    private CraftingToastSound curSound;
    private String customSoundInput = "";
    private boolean usingCustom = false;

    protected CraftingSoundConfigScreen(Screen parent) {
        super(Component.literal("AE2 Crafting Toast Sound Settings")  );
        this.parent = parent;
    }

    private CraftingToastSound parseSoundFromString(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }

        try {
            for (CraftingToastSound sound : CraftingToastSound.values()) {
                if (sound.name().equalsIgnoreCase(text)) {
                    return sound;
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    private boolean isEnumName(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }

        try {
            for (CraftingToastSound sound : CraftingToastSound.values()) {
                if (sound.name().equalsIgnoreCase(input)) {
                    return true;
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int startY = 30;
        int buttonWidth = 90;
        int buttonHeight = 15;
        int spacing = 18;
        int columnSpacing = 95;

        int y = startY;
        int column = 0;
        int leftX = centerX - columnSpacing;
        int rightX = centerX + 5;

        for (CraftingToastSound sound : CraftingToastSound.values()) {
            boolean isSelected = this.curSound == sound && !this.usingCustom;
            String label = (isSelected ? "● " : "○ ") + sound.getDisplayName();
            int x = (column == 0) ? leftX : rightX;

            Button button = Button.builder(Component.literal(label), btn -> {
                this.curSound = sound;
                this.usingCustom = false;
                this.customSoundInput = sound.name();
                PersistentConfig.save(sound.name());
                this.rebuildWidgets();
            }).bounds(x, y, buttonWidth, buttonHeight).build();

            this.addRenderableWidget(button);
            column++;
            if (column >= 2) {
                column = 0;
                y += spacing;
            }
        }

        if (column != 0) {
            y += spacing;
        }

        y += 15;
        int wideButtonWidth = buttonWidth * 2 + 5;
        this.customPathBox = new EditBox(this.font, centerX - wideButtonWidth / 2, y, wideButtonWidth, buttonHeight, Component.literal("Sound name"));
        if (this.usingCustom && !this.customSoundInput.isEmpty()) {
            String displayValue = this.customSoundInput;
            if (this.customSoundInput.contains(":")) {
                String[] parts = this.customSoundInput.split(":", 2);
                if (AE2CTS.MOD_ID.equals(parts[0])) {
                    displayValue = parts[1];
                }
            }

            this.customPathBox.setValue(displayValue);
        }

        this.customPathBox.setResponder(path -> {
            if (path != null && !path.isEmpty()) {
                this.usingCustom = true;
                String formattedPath = path.contains(":") ? path : "ae2cts:" + path;
                this.customSoundInput = formattedPath;
                PersistentConfig.save(formattedPath);
                if (this.playButton != null) {
                    this.playButton.active = SoundUtils.getSoundEvent(formattedPath) != null;
                }
            } else if (this.playButton != null) {
                this.playButton.active = !this.usingCustom;
            }
        });

        this.addRenderableWidget(customPathBox);
        y += 30;

        this.playButton = Button.builder(Component.literal("▶Play"), btn -> playTestSound())
                .bounds(centerX - wideButtonWidth / 2, y, wideButtonWidth, buttonHeight)
                .build();
        this.addRenderableWidget(this.playButton);
        y += spacing;
        y += 10;

        int doneButtonWidth = 60;
        this.addRenderableWidget(Button.builder(Component.literal("Confirm"), btn -> Objects.requireNonNull(this.minecraft).setScreen(this.parent))
                .bounds(centerX - doneButtonWidth / 2, y, doneButtonWidth, buttonHeight)
                .build());

        updatePlayButtonState();
    }

    private void updatePlayButtonState() {
        if (this.playButton != null) {
            if (!this.usingCustom) {
                this.playButton.active = true;
                return;
            }

            String curValue = this.customPathBox.getValue();
            if (!curValue.isEmpty()) {
                this.playButton.active = SoundUtils.getSoundEvent(curValue) != null;
            } else {
                this.playButton.active = true;
            }
        }
    }

    private void playTestSound() {
        String path = this.customPathBox.getValue();
        if (!path.isEmpty()) {
            var event = SoundUtils.getSoundEvent(path);
            if (event != null) {
                Objects.requireNonNull(this.minecraft).getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(event), 1f));
                return;
            }
        }

        if (this.curSound.hasSound()) {
            Objects.requireNonNull(this.minecraft).getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(this.curSound.getSoundEvent()), 1f));
        }
    }

    @Override
    public void render(@NotNull GuiGraphics draw, int mouseX, int mouseY, float partialTick) {
        this.renderMenuBackground(draw);
        super.render(draw, mouseX, mouseY, partialTick);

        draw.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xffffff);
        if (this.customPathBox != null) {
            int labelY = this.customPathBox.getY() - 12;
            draw.drawString(this.font, "Custom Sound Id (Optional)", this.customPathBox.getX(), labelY, 0xffffff, false);

            String cur = this.customPathBox.getValue();
            if (!cur.isEmpty()) {
                boolean isValid = SoundUtils.getSoundEvent(cur) != null;
                String message = isValid ? "✓ OK" : "✗ Invalid";
                int color = isValid ? 0x00ff00 : 0xff0000;
                int msgY = this.customPathBox.getY() + this.customPathBox.getHeight() + 2;
                draw.drawString(this.font, message, this.customPathBox.getX(), msgY, color, false);
            }
        }

        draw.drawCenteredString(this.font, "Examples: crafting_complete.ogg or ae2cts:crafting_complete", this.width / 2, this.height - 20, 0xaaaaaa);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }
}
