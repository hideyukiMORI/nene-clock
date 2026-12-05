package io.github.hideyukimori.neneclock.ui.swing;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.hideyukimori.neneclock.domain.RgbColor;
import io.github.hideyukimori.neneclock.domain.UserSettings;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.Test;

/** 設定画面の自前の部品が、キーボードでも操作できること（Issue #144）。 */
class KeyboardControlTest {

    private static final UiTheme THEME = UiTheme.of(UserSettings.defaults(), new Font(Font.SANS_SERIF, Font.PLAIN, 13));

    @Test
    void pressablePartsStopOnTabAndAnswerSpaceAndEnter() {
        // 🔴 自前の部品はフォーカスもキー入力も扱わず、マウスでしか操作できなかった（Issue #144）。
        AtomicInteger pressed = new AtomicInteger();
        ToggleSwitch toggle = new ToggleSwitch();
        toggle.onToggled(pressed::incrementAndGet);
        DetailButton detail = new DetailButton();
        detail.onPressed(pressed::incrementAndGet);
        IconButton icon = new IconButton(ChromeIcon.BACK);
        icon.onPressed(pressed::incrementAndGet);
        MoodChip chip = new MoodChip();
        chip.onPressed(pressed::incrementAndGet);
        ColourSwatch swatch = new ColourSwatch(RgbColor.DEFAULT_FONT);
        swatch.onChosen(colour -> pressed.incrementAndGet());

        List<JComponent> parts =
                List.of(toggle.component(), detail.component(), icon.component(), chip.component(), swatch.component());
        for (JComponent part : parts) {
            assertThat(part.isFocusable()).as("%s は Tab で止まる", part).isTrue();
            press(part, "SPACE");
            press(part, "ENTER");
        }

        assertThat(pressed).hasValue(parts.size() * 2);
    }

    @Test
    void segmentedChoiceMovesWithArrowsAndCyclesWithSpace() {
        SegmentedChoice choice = new SegmentedChoice(2);
        List<Integer> chosen = new ArrayList<>();
        choice.onChosen(chosen::add);
        choice.renderSelection(0, List.of("12", "24"), THEME);

        press(choice.component(), "LEFT");
        press(choice.component(), "RIGHT");
        choice.renderSelection(1, List.of("12", "24"), THEME);
        press(choice.component(), "RIGHT");
        press(choice.component(), "SPACE");

        // 端では動かない（同じ値を送る。同じ値は受け手が弾く）。Space は端から先頭へ戻る。
        assertThat(chosen).containsExactly(0, 1, 1, 0);
    }

    @Test
    void sliderStepsWhileHeldAndSettlesOnceOnRelease() {
        // 押し続けて値を流しても、保存は離したときの 1 回（ADR 0024）。
        ValueSlider slider = new ValueSlider(0, 100);
        List<Integer> moved = new ArrayList<>();
        List<Integer> settled = new ArrayList<>();
        // 実際の画面では、動いた値は描き直しを経て renderValue で戻ってくる。
        slider.onMoved(value -> {
            moved.add(value);
            slider.renderValue(value, THEME);
        });
        slider.onSettled(settled::add);
        slider.renderValue(50, THEME);

        press(slider.component(), "RIGHT");
        press(slider.component(), "RIGHT");
        press(slider.component(), "UP");
        press(slider.component(), "released UP");
        press(slider.component(), "PAGE_DOWN");
        press(slider.component(), "released PAGE_DOWN");
        press(slider.component(), "END");
        press(slider.component(), "END");
        press(slider.component(), "released END");

        assertThat(moved).containsExactly(51, 52, 53, 43, 100, 100);
        assertThat(settled).containsExactly(53, 43, 100);
    }

    /** そのキーに結ばれた意図を、フォーカスを持っているときと同じ経路で呼ぶ。 */
    private static void press(JComponent part, String key) {
        Object name = part.getInputMap(JComponent.WHEN_FOCUSED).get(KeyStroke.getKeyStroke(key));
        assertThat(name).as("%s に %s が結ばれている", part.getClass(), key).isNotNull();
        Action action = part.getActionMap().get(name);
        action.actionPerformed(null);
    }
}
