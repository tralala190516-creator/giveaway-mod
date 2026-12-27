package sk.giveaway;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Giveaway Mod: vyber hry, nastavenie a cela obrazovka s animaciou. */
public class GiveawayScreen extends Screen {
    private enum View { PICK, SETUP, ROUND }
    private View view = View.PICK;

    public GiveawayScreen() { super(Component.literal("Giveaways")); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        int cx = width / 2;
        if (view == View.ROUND) return;
        if (view == View.PICK) {
            for (int i = 0; i < Round.GAMES.length; i++) {
                final int index = i;
                String label = (i == Round.gameIndex ? "> " : "") + Round.GAMES[i];
                button(label, cx - 160 + (i % 2) * 166, 34 + (i / 2) * 24, 156,
                        () -> { Round.gameIndex = index; view = View.SETUP; rebuildWidgets(); });
            }
            button("Close", cx - 160, height - 32, 156, this::onClose);
            return;
        }
        field(cx, 40, Round.prize, v -> Round.prize = v);
        button("Time: " + Round.duration + "s", cx - 160, 68, 104, () -> {
            Round.duration = Round.duration >= 120 ? 15 : Round.duration + 15;
            rebuildWidgets();
        });
        button("Test player", cx - 52, 68, 104, () -> Round.join("test_player"));
        button("START", cx + 56, 68, 104, () -> {
            Round.begin();
            view = View.ROUND;
            rebuildWidgets();
        });
        button("Back", cx - 160, height - 32, 104, () -> { view = View.PICK; rebuildWidgets(); });
        button("New round", cx - 52, height - 32, 104, Round::reset);
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 20).build());
    }

    private void field(int cx, int y, String value, java.util.function.Consumer<String> save) {
        EditBox box = new EditBox(font, cx - 108, y, 216, 20, Component.empty());
        box.setMaxLength(40);
        box.setValue(value);
        box.setResponder(save);
        addRenderableWidget(box);
    }

    @Override
    public void tick() {
        Round.tick();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int cx = width / 2;
        switch (view) {
            case PICK -> g.centeredText(font, "GIVEAWAY MOD - pick a game", cx, 14, 0xFFFFD700);
            case SETUP -> {
                g.centeredText(font, Round.game().toUpperCase(), cx, 14, 0xFFFFD700);
                g.text(font, "Prize", cx - 160, 44, 0xFFFFFFFF);
                g.centeredText(font, "Players: " + Round.players.size() + "   (Test player adds one)", cx, 100, 0xFFAAAAAA);
            }
            case ROUND -> {
                g.fill(0, 0, width, height, 0xCC101018);
                Games.render(g, font, width, height);
                String line = Round.live
                        ? Round.secondsLeft() + "s   " + Round.players.size() + " players   prize " + Round.prize
                        : "ROUND OVER";
                g.centeredText(font, line, cx, height - 26, Round.live ? 0xFFFFFFFF : 0xFFFFD700);
                Fx.banner(g, font, width, height, Round.winner);
            }
        }
    }
}
