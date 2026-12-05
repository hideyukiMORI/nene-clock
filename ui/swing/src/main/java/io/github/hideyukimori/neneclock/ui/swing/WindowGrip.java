package io.github.hideyukimori.neneclock.ui.swing;

import java.awt.GraphicsConfiguration;
import java.awt.MouseInfo;
import java.awt.PointerInfo;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.geom.AffineTransform;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * 窓を掴んで動かす唯一の経路（ADR 0019）。時計の窓と設定画面が同じものを使う。
 *
 * <p>🔴 ドラッグは実ピクセルで決める。ポインタは {@link MouseInfo} から取り、位置は {@link WindowDrag} が決める。
 * 窓ごとに書き分けると、尺度の違う画面をまたいだときの食い違い（ADR 0019）を片方だけ踏む。
 */
final class WindowGrip {

    private final Window window;

    /** 掴んでいる間だけ在る。掴んでいなければ動かさない。 */
    private @Nullable WindowDrag drag;

    WindowGrip(Window window) {
        this.window = Objects.requireNonNull(window, "window");
    }

    /** 離した。次に掴むまで動かさない。 */
    void release() {
        drag = null;
    }

    /**
     * 掴み点を覚える。ポインタと窓は、それぞれ<b>自分が載っている画面</b>で読む。
     *
     * <p>ポインタを読めないことがある（{@link MouseInfo#getPointerInfo()} は null を返しうる）。
     * そのときは掴まない。掴んでいなければ動かさないので、窓は静かに留まる。
     *
     * <p>🔑 窓の側も<b>ポインタの画面</b>で読む。ドラッグ中、ポインタは常に窓の上にある。
     * 窓自身の {@code GraphicsConfiguration} は、ピアが既に別の画面の変換を掛けている瞬間にも
     * 古い画面を返し続ける（実測・ADR 0019）。ポインタの画面のほうが、ピアの見ている現実に近い。
     */
    void grab() {
        grabAt(MouseInfo.getPointerInfo());
    }

    private void grabAt(@Nullable PointerInfo pointer) {
        GraphicsConfiguration windowScreen = window.getGraphicsConfiguration();
        if (pointer == null || windowScreen == null) {
            drag = null;
            return;
        }
        ScreenSpace pointerSpace = spaceOf(pointer.getDevice().getDefaultConfiguration());
        drag = WindowDrag.grabbedAt(pointer.getLocation(), pointerSpace, window.getBounds(), pointerSpace);
    }

    /**
     * 掴んだ点を保ったまま窓を動かす（ADR 0019）。
     *
     * <p>🔴 ポインタは {@link MouseInfo#getPointerInfo()} から取る。{@code getXOnScreen()} は
     * <b>イベント源（窓）が載っている画面</b>の尺度で返すので、ポインタが別の画面に入った瞬間から
     * 嘘になる（実測 1282px の食い違い）。{@code getPointerInfo()} は<b>ポインタ自身の画面</b>の
     * 尺度で返し、その画面も一緒に答える。
     *
     * <p>読めないイベントは黙って飛ばす。
     */
    void drag() {
        PointerInfo pointer = MouseInfo.getPointerInfo();
        if (pointer == null) {
            return;
        }
        moveByCompensation(pointer);
    }

    /**
     * 狙った実ピクセルを、ピアの変換を見越して打ち消した Java 座標へ直して渡す。
     *
     * <p>渡すのは窓の<b>大きさ</b>だけで、現在位置は渡さない。位置を足し込まないので誤差が
     * 累積しない。
     */
    private void moveByCompensation(PointerInfo pointer) {
        WindowDrag grabbed = drag;
        GraphicsConfiguration windowScreen = window.getGraphicsConfiguration();
        if (grabbed == null || windowScreen == null) {
            return;
        }
        ScreenSpace pointerSpace = spaceOf(pointer.getDevice().getDefaultConfiguration());
        window.setLocation(grabbed.locationFor(pointer.getLocation(), pointerSpace, window.getSize(), pointerSpace));
    }

    /**
     * 画面の記述（原点と尺度）を読む。
     *
     * <p>原点は {@code getBounds()}（実ピクセル）、尺度は既定の変換から取る。**画面の一覧は
     * 尋ねない**（{@code GraphicsEnvironment} の禁止は維持する・ARC-007）。窓とポインタが、
     * それぞれ自分の画面について答える。
     */
    private static ScreenSpace spaceOf(GraphicsConfiguration screen) {
        Rectangle bounds = screen.getBounds();
        AffineTransform transform = screen.getDefaultTransform();
        return ScreenSpace.of(bounds.x, bounds.y, transform.getScaleX(), transform.getScaleY());
    }
}
