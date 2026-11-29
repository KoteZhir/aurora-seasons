package dev.aurora;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.IntConsumer;

public class AuroraScreen extends Screen {
    private static final String[] SEASONS = {"autumn", "winter", "off"};
    private static final String[] SEASON_NAMES = {"Осень", "Зима", "Выкл"};
    private static final String[] CAPES = {"aurora", "autumn", "winter", "off"};
    private static final String[] CAPE_NAMES = {"Aurora", "Осенний", "Зимний", "Выкл"};

    public AuroraScreen() {
        super(Text.literal("Aurora Seasons"));
    }

    private static int idx(String[] a, String v) {
        for (int i = 0; i < a.length; i++) if (a[i].equals(v)) return i;
        return 0;
    }

    private static Text seasonText() {
        return Text.literal("Погода: " + SEASON_NAMES[idx(SEASONS, Config.season)]);
    }

    private static Text atmoText() {
        return Text.literal("Атмосфера: " + (Config.atmosphere ? "Вкл" : "Выкл"));
    }

    private static Text capeText() {
        return Text.literal("Плащ: " + CAPE_NAMES[idx(CAPES, Config.cape)]);
    }

    @Override
    protected void init() {
        int w = 200, h = 20, x = width / 2 - w / 2, y = height / 2 - 70;

        addDrawableChild(ButtonWidget.builder(seasonText(), b -> {
            Config.season = SEASONS[(idx(SEASONS, Config.season) + 1) % SEASONS.length];
            b.setMessage(seasonText());
        }).dimensions(x, y, w, h).build());

        addDrawableChild(new Slider(x, y + 26, w, h, "Плотность", Config.density, v -> Config.density = v));
        addDrawableChild(new Slider(x, y + 52, w, h, "Ветер", Config.wind, v -> Config.wind = v));

        addDrawableChild(ButtonWidget.builder(atmoText(), b -> {
            Config.atmosphere = !Config.atmosphere;
            b.setMessage(atmoText());
        }).dimensions(x, y + 78, w, h).build());

        addDrawableChild(ButtonWidget.builder(capeText(), b -> {
            Config.cape = CAPES[(idx(CAPES, Config.cape) + 1) % CAPES.length];
            b.setMessage(capeText());
        }).dimensions(x, y + 104, w, h).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(x, y + 136, w, h).build());
    }

    @Override
    public void removed() {
        Config.save();
    }

    private static class Slider extends SliderWidget {
        private final String label;
        private final IntConsumer setter;

        Slider(int x, int y, int w, int h, String label, int value, IntConsumer setter) {
            super(x, y, w, h, Text.empty(), value / 100.0);
            this.label = label;
            this.setter = setter;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(label + ": " + (int) Math.round(value * 100)));
        }

        @Override
        protected void applyValue() {
            setter.accept((int) Math.round(value * 100));
        }
    }
}
