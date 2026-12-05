package io.github.hideyukimori.neneclock.ui.swing;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;
import java.util.Objects;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

/**
 * 自前描画の部品をキーボードで操作できるようにする唯一の入口（FR-045 / Issue #144）。
 *
 * <p>設定画面の部品は既製の見た目を避けるため {@code JPanel} に自分で描いている。そのままだと
 * フォーカスもキー入力も扱わず、マウスでしか操作できない。部品ごとに書き分けると、Tab で止まる部品と
 * 止まらない部品、枠が出る部品と出ない部品が混ざる。だから 3 つのことをここに閉じる。
 *
 * <ol>
 *   <li>Tab で止まる（フォーカスを受け取る）。マウスで押してもフォーカスは移さない（枠がマウスの操作のたびに出ないように）
 *   <li>キーを意図へ結ぶ。押して決まる部品は Space と Enter
 *   <li>フォーカスがあることを枠で見せる（{@link #paintFocus}）
 * </ol>
 */
public final class KeyboardControl {

    private static final float RING = 1.5f;
    private static final double RING_INSET = RING / 2.0;
    private static final double RING_ARC = 8.0;

    private KeyboardControl() {}

    /** 押して決まる部品。Space と Enter を押したことにする。 */
    public static void pressable(JComponent surface, Runnable pressed) {
        Objects.requireNonNull(pressed, "pressed");
        keys(surface, Map.of(KeyStroke.getKeyStroke("SPACE"), pressed, KeyStroke.getKeyStroke("ENTER"), pressed));
    }

    /** キーと意図の組を結ぶ。キーの書き方は {@link KeyStroke#getKeyStroke(String)}（例: {@code "LEFT"}・{@code "released LEFT"}）。 */
    public static void keys(JComponent surface, Map<KeyStroke, Runnable> bindings) {
        Objects.requireNonNull(surface, "surface");
        Objects.requireNonNull(bindings, "bindings");
        focusable(surface);
        bindings.forEach((stroke, action) -> {
            String name = "neneclock:" + stroke;
            surface.getInputMap(JComponent.WHEN_FOCUSED).put(stroke, name);
            surface.getActionMap().put(name, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    action.run();
                }
            });
        });
    }

    /**
     * フォーカスがあるときだけ、部品の縁に枠を描く。部品の {@code paintComponent} の最後で呼ぶ。
     *
     * <p>色は文字の色。地の色（{@code wash}）にも強調の色（{@code accent}）にも載るので、部品を選ばない。
     */
    public static void paintFocus(Graphics2D canvas, JComponent surface, Palette palette) {
        paintFocus(
                canvas,
                surface,
                palette,
                new RoundRectangle2D.Double(0, 0, surface.getWidth(), surface.getHeight(), RING_ARC, RING_ARC));
    }

    /**
     * 部品の箱より小さく描く部品（つまみ・分節・帯）は、描いた形 {@code drawn} の縁に枠を描く。
     * 枠の太さの分だけ内側へ寄せるのはここの仕事で、呼ぶ側は描いた形をそのまま渡すだけ。
     */
    public static void paintFocus(Graphics2D canvas, JComponent surface, Palette palette, RoundRectangle2D drawn) {
        if (!surface.isFocusOwner()) {
            return;
        }
        Graphics2D ring = (Graphics2D) canvas.create();
        TextRendering.smooth(ring);
        ring.setStroke(new BasicStroke(RING));
        ring.setColor(palette.text());
        ring.draw(new RoundRectangle2D.Double(
                drawn.getX() + RING_INSET,
                drawn.getY() + RING_INSET,
                drawn.getWidth() - RING_INSET * 2,
                drawn.getHeight() - RING_INSET * 2,
                drawn.getArcWidth(),
                drawn.getArcHeight()));
        ring.dispose();
    }

    private static void focusable(JComponent surface) {
        if (Boolean.TRUE.equals(surface.getClientProperty(KeyboardControl.class))) {
            return;
        }
        surface.putClientProperty(KeyboardControl.class, true);
        surface.setFocusable(true);
        surface.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent event) {
                surface.repaint();
            }

            @Override
            public void focusLost(FocusEvent event) {
                surface.repaint();
            }
        });
    }
}
