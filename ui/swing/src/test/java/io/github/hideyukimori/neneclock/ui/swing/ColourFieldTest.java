package io.github.hideyukimori.neneclock.ui.swing;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.hideyukimori.neneclock.domain.RgbColor;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import org.junit.jupiter.api.Test;

class ColourFieldTest {

    @Test
    void dragShowsEveryColourButChoosesOnceOnRelease() {
        // 🔴 色の面を掴んで動かすと、1 歩ごとに保存していた（Issue #143 と同じ形）。
        //    動いた色は全部届き、決まった色は離したときの 1 回だけ届くこと（ADR 0024）。
        ColourField field = new ColourField();
        List<RgbColor> moving = new ArrayList<>();
        List<RgbColor> chosen = new ArrayList<>();
        field.onColourMoved(moving::add);
        field.onColourChosen(chosen::add);
        JComponent surface = field.component();
        surface.setSize(400, 200);

        send(surface, MouseEvent.MOUSE_PRESSED, 20, 40);
        send(surface, MouseEvent.MOUSE_DRAGGED, 80, 60);
        send(surface, MouseEvent.MOUSE_DRAGGED, 140, 90);
        send(surface, MouseEvent.MOUSE_DRAGGED, 200, 120);
        send(surface, MouseEvent.MOUSE_RELEASED, 200, 120);

        assertThat(moving).hasSize(4);
        assertThat(chosen).containsExactly(moving.get(moving.size() - 1));
    }

    @Test
    void releasingWithoutGrabbingChoosesNothing() {
        ColourField field = new ColourField();
        List<RgbColor> chosen = new ArrayList<>();
        field.onColourChosen(chosen::add);
        JComponent surface = field.component();
        surface.setSize(400, 200);

        send(surface, MouseEvent.MOUSE_RELEASED, 200, 120);

        assertThat(chosen).isEmpty();
    }

    private static void send(JComponent surface, int id, int x, int y) {
        surface.dispatchEvent(
                new MouseEvent(surface, id, 0L, InputEvent.BUTTON1_DOWN_MASK, x, y, 1, false, MouseEvent.BUTTON1));
    }
}
