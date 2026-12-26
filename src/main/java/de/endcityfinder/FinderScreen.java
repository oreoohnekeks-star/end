package de.endcityfinder;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

final class FinderScreen extends Screen {
    private final EndCityScanner scanner;
    private final Settings settings;
    private final KeyMapping menuKey;
    private final KeyMapping toggleKey;
    /** Taste, die gerade neu belegt wird, sonst null. */
    private KeyMapping waiting;

    FinderScreen(EndCityScanner scanner, Settings settings, KeyMapping menuKey, KeyMapping toggleKey) {
        super(Component.literal("End City Finder"));
        this.scanner = scanner;
        this.settings = settings;
        this.menuKey = menuKey;
        this.toggleKey = toggleKey;
    }

    @Override
    protected void init() {
        int x = width / 2 - 110;
        int y = 45;

        add("Anzeige: " + (settings.visible ? "AN" : "AUS"), x, y, () -> settings.visible = !settings.visible);
        add("Suchradius: " + settings.radius + " Blöcke", x, y + 24, () -> {
            settings.radius = switch (settings.radius) {
                case 2000 -> 5000;
                case 5000 -> 10000;
                default -> 2000;
            };
            scanner.setRadius(settings.radius);
        });
        add("Anzahl in der Liste: " + settings.count, x, y + 48,
                () -> settings.count = settings.count == 10 ? 3 : settings.count == 3 ? 5 : 10);
        add(keyLabel("Taste Menü", menuKey), x, y + 72, () -> waiting = menuKey);
        add(keyLabel("Taste Anzeige an/aus", toggleKey), x, y + 96, () -> waiting = toggleKey);
        add("Neu suchen", x, y + 120, scanner::rescan);
        add("Fertig", x, y + 144, this::onClose);
    }

    private void add(String label, int x, int y, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), button -> {
            action.run();
            settings.save();
            if (minecraft.screen == this) {
                rebuildWidgets();
            }
        }).bounds(x, y, 220, 20).build());
    }

    private String keyLabel(String name, KeyMapping key) {
        return name + ": " + (waiting == key ? "> Taste drücken <" : key.getTranslatedKeyMessage().getString());
    }

    private void bind(InputConstants.Key key) {
        waiting.setKey(key);
        waiting = null;
        KeyMapping.resetMapping();
        minecraft.options.save();
        rebuildWidgets();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (waiting != null) {
            // Esc entfernt die Belegung
            bind(event.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(event));
            return true;
        }
        if (menuKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (waiting != null) {
            bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private String status() {
        if (minecraft.getSingleplayerServer() == null) {
            return "Geht nur im Einzelspieler, nicht auf Servern.";
        }
        if (minecraft.player == null || minecraft.player.level().dimension() != Level.END) {
            return "Du bist nicht im End. Die Suche startet dort.";
        }
        if (scanner.error() != null) {
            return "Fehler bei der Suche: " + scanner.error();
        }
        return scanner.isScanning() ? "Suche läuft: " + scanner.progress() + "%" : "Suche fertig.";
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, 14, 0xFFFFFFFF);
        graphics.drawCenteredString(font, status(), width / 2, 28, 0xFFFFFF55);
    }
}
