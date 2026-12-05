package io.github.hideyukimori.neneclock.ui.swing;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntConsumer;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import org.jspecify.annotations.Nullable;

/**
 * 値を選ぶ帯。**範囲は外から渡す。**
 *
 * <p>この部品からは範囲外の値が出てこない。文字の大きさ（FR-041）にも透明度（FR-044 / FR-046）にも
 * 使うが、範囲を知っているのは呼ぶ側であって、この部品ではない。
 *
 * <p>🔑 宛先は 2 つある（ADR 0024）。押している間の値は {@link #onMoved}、離したときの値は
 * {@link #onSettled} へ出る。保存するのは離したときだけでよい。
 */
public final class ValueSlider {

    private static final int HEIGHT = 22;
    private static final int WIDTH = 220;
    private static final int TRACK = 4;
    private static final int KNOB = 14;
    private static final int PAGE = 10;

    private final JPanel surface = new JPanel(null) {
        @Override
        protected void paintComponent(Graphics graphics) {
            paintTrack(graphics);
        }
    };

    private final int minimum;
    private final int maximum;

    private IntConsumer moved = value -> {};
    private IntConsumer settled = value -> {};
    private @Nullable Palette palette;
    private int value;

    /** 動かせる範囲を決めて組み立てる。 */
    public ValueSlider(int minimum, int maximum) {
        this.minimum = minimum;
        this.maximum = maximum;
        this.value = minimum;
        surface.setOpaque(false);
        surface.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        MouseAdapter pointer = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                moved.accept(valueAt(event.getX()));
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                moved.accept(valueAt(event.getX()));
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                settled.accept(valueAt(event.getX()));
            }
        };
        surface.addMouseListener(pointer);
        surface.addMouseMotionListener(pointer);
        listenToTheKeyboard();
    }

    /**
     * ← ↓ で 1 段下げ、→ ↑ で 1 段上げる。PageDown / PageUp は 10 段、Home / End は端まで。
     *
     * <p>押している間は映すだけで、キーを離したときに決まる（ADR 0024）。押し続けて値を流しても、保存は 1 回。
     */
    private void listenToTheKeyboard() {
        Map<KeyStroke, Runnable> bindings = new HashMap<>();
        Map<String, Integer> steps =
                Map.of("LEFT", -1, "DOWN", -1, "RIGHT", 1, "UP", 1, "PAGE_DOWN", -PAGE, "PAGE_UP", PAGE);
        steps.forEach((key, step) -> {
            bindings.put(KeyStroke.getKeyStroke(key), () -> moved.accept(clamp(value + step)));
            bindings.put(KeyStroke.getKeyStroke("released " + key), () -> settled.accept(value));
        });
        bindings.put(KeyStroke.getKeyStroke("HOME"), () -> moved.accept(minimum));
        bindings.put(KeyStroke.getKeyStroke("released HOME"), () -> settled.accept(value));
        bindings.put(KeyStroke.getKeyStroke("END"), () -> moved.accept(maximum));
        bindings.put(KeyStroke.getKeyStroke("released END"), () -> settled.accept(value));
        KeyboardControl.keys(surface, bindings);
    }

    private int clamp(int candidate) {
        return Math.min(maximum, Math.max(minimum, candidate));
    }

    /** 画面に載せるための Swing 部品。 */
    public JComponent component() {
        return surface;
    }

    /** 押している間に値が動いたことの宛先を 1 度だけ結ぶ。映すだけで、保存しない。 */
    public void onMoved(IntConsumer action) {
        this.moved = Objects.requireNonNull(action, "action");
    }

    /** 離して値が決まったことの宛先を 1 度だけ結ぶ。動いた値と同じでも必ず届く（ADR 0024）。 */
    public void onSettled(IntConsumer action) {
        this.settled = Objects.requireNonNull(action, "action");
    }

    /** 現在値と配色を反映する。 */
    public void renderValue(int current, UiTheme theme) {
        this.value = current;
        this.palette = Objects.requireNonNull(theme, "theme").palette();
        surface.repaint();
    }

    private int valueAt(int x) {
        int usable = Math.max(1, surface.getWidth() - KNOB);
        double ratio = Math.min(1.0, Math.max(0.0, (x - KNOB / 2.0) / usable));
        return minimum + (int) Math.round(ratio * (maximum - minimum));
    }

    private double ratioOfCurrent() {
        return (value - minimum) / (double) Math.max(1, maximum - minimum);
    }

    private void paintTrack(Graphics graphics) {
        Palette palette = this.palette;
        if (palette == null) {
            return;
        }
        Graphics2D canvas = (Graphics2D) graphics.create();
        TextRendering.smooth(canvas);
        double top = (HEIGHT - TRACK) / 2.0;
        double usable = Math.max(1, surface.getWidth() - KNOB);
        double filled = ratioOfCurrent() * usable;
        canvas.setColor(palette.wash());
        canvas.fill(new RoundRectangle2D.Double(KNOB / 2.0, top, usable, TRACK, TRACK, TRACK));
        canvas.setColor(palette.accent());
        canvas.fill(new RoundRectangle2D.Double(KNOB / 2.0, top, Math.max(TRACK, filled), TRACK, TRACK, TRACK));
        canvas.setColor(palette.text());
        canvas.fill(new Ellipse2D.Double(filled, (HEIGHT - KNOB) / 2.0, KNOB, KNOB));
        KeyboardControl.paintFocus(
                canvas, surface, palette, new RoundRectangle2D.Double(0, 0, usable + KNOB, HEIGHT, KNOB, KNOB));
        canvas.dispose();
    }
}
