package io.github.hideyukimori.neneclock.ui.swing;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import org.junit.jupiter.api.Test;

class ValueSliderTest {

    private static final int WIDTH = 220;
    private static final int HEIGHT = 22;

    @Test
    void dragShowsEveryStepButSettlesOnceOnRelease() {
        // 🔴 ドラッグ中、値が 1 段変わるたびに保存していた（Issue #143）。
        //    動いた値は映すために全部届き、決まった値は離したときに 1 回だけ届くこと（ADR 0024）。
        ValueSlider slider = new ValueSlider(0, 100);
        List<Integer> moved = new ArrayList<>();
        List<Integer> settled = new ArrayList<>();
        slider.onMoved(moved::add);
        slider.onSettled(settled::add);
        JComponent surface = slider.component();
        surface.setSize(WIDTH, HEIGHT);

        press(surface, MouseEvent.MOUSE_PRESSED, 7);
        press(surface, MouseEvent.MOUSE_DRAGGED, 60);
        press(surface, MouseEvent.MOUSE_DRAGGED, 110);
        press(surface, MouseEvent.MOUSE_DRAGGED, 213);
        press(surface, MouseEvent.MOUSE_RELEASED, 213);

        assertThat(moved).containsExactly(0, 26, 50, 100);
        assertThat(settled).containsExactly(100);
    }

    @Test
    void aClickWithoutMovingStillSettles() {
        // 決まった値は、映している値と同じでも必ず届く。重複を弾くと、押して離しただけでは保存されない。
        ValueSlider slider = new ValueSlider(0, 100);
        List<Integer> settled = new ArrayList<>();
        slider.onSettled(settled::add);
        JComponent surface = slider.component();
        surface.setSize(WIDTH, HEIGHT);

        press(surface, MouseEvent.MOUSE_PRESSED, 110);
        press(surface, MouseEvent.MOUSE_RELEASED, 110);

        assertThat(settled).containsExactly(50);
    }

    static void press(JComponent surface, int id, int x) {
        surface.dispatchEvent(new MouseEvent(
                surface, id, 0L, InputEvent.BUTTON1_DOWN_MASK, x, HEIGHT / 2, 1, false, MouseEvent.BUTTON1));
    }
}
