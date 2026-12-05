# アーキテクチャ決定記録（ADR）

トレードオフのある判断を、**理由ごと**残す場所。正本ドキュメントが「いま何が規範か」を書くのに対し、
ADR は「なぜそう決めたか」「何を却下したか」を書く。

## 書き方

- 連番 4 桁 ＋ kebab の題名: `NNNN-short-kebab-title.md`
- `0000-template.md` を複製して書く
- 状態は `提案` / `受理` / `却下` / `置換（→ NNNN）`
- **却下した選択肢を必ず書く。** 再提案は、その理由への反論から始めること
- 受理された ADR を後から書き換えない。変えるときは新しい ADR で置き換える

## 一覧

| ADR | 題名 | 状態 |
| --- | --- | --- |
| [0001](0001-strictness-is-mechanically-enforced.md) | 厳格さは機械で強制する | 受理 |
| [0002](0002-initial-build-toolchain.md) | 初期ビルドツールチェーン | 受理 |
| [0003](0003-settings-schema-migration.md) | 設定スキーマの移行方針 | 受理 |
| [0004](0004-settings-state-owner.md) | 現在の設定の所有者を application に置く | 受理 |
| [0005](0005-composition-root-owns-the-terminal.md) | 端末とプロセス終了コードは合成ルートが持つ | 受理 |
| [0006](0006-typefaces-are-bundled-not-discovered.md) | 書体は同梱する。実行環境からは読まない | 受理 |
| [0007](0007-one-colour-type-two-roles.md) | 色の型は 1 つにし、役割は成分名で語る | 受理 |
| [0008](0008-the-window-is-the-clock.md) | 窓そのものを時計にする。枠と設定タブをやめる | 受理 |
| [0009](0009-language-is-a-setting-not-a-locale.md) | 言語は設定であって、実行環境のロケールではない | 受理 |
| [0010](0010-no-button-that-does-nothing.md) | 押しても何も起きないボタンを置かない（移動アイコンをやめる） | 受理 |
| [0011](0011-transparency-is-asked-for-not-assumed.md) | 半透明は「頼んで、断られたら諦める」 | 置換（→ 0012） |
| [0012](0012-transparency-is-dropped-the-artefact-is-not-ours.md) | 透明度をやめる。ちらつきはアプリの外にあった | 受理 |
| [0013](0013-windows-is-distributed-as-a-jpackage-msi.md) | Windows へは jpackage の MSI で配る。作るのは CI の Windows ランナー | 受理 |
| [0014](0014-a-portable-zip-sits-beside-the-msi.md) | MSI の隣にポータブル zip を置く。1 ファイルの exe は作らない | 受理 |
| [0015](0015-linux-is-distributed-as-a-deb.md) | Linux（Ubuntu）へは .deb で配る。同じ app-image から、同じ task で | 受理 |
| [0016](0016-verification-is-selected-from-the-diff.md) | 検証は差分から選ぶ。ゲートは 1 つのまま、回す回数を決める | 受理 |
| [0017](0017-the-window-is-sized-by-padding-not-by-a-window-size.md) | 窓の大きさは「余白」で変える。窓サイズという設定は持たない | 受理 |
| [0018](0018-the-window-knows-which-screen-it-is-on.md) | 窓は自分が載っている画面の変化を知る。ドラッグは画面座標で決める | 置換（→ 0019） |
| [0019](0019-the-desktop-is-not-one-coordinate-space.md) | デスクトップは 1 つの座標空間ではない。ドラッグは実ピクセルで計算する | 受理 |
| [0020](0020-the-store-is-a-fourth-channel-wrapped-from-the-same-app-image.md) | Microsoft Store を 4 つ目の配布経路にする。同じ app-image を MSIX に包む | 受理 |
| [0021](0021-the-window-is-never-wider-than-its-chrome-requires.md) | 窓の下限は「クロームが収まる大きさ」だけにする。固定の 320×160 をやめる | 受理 |
| [0022](0022-distributables-are-built-once-and-published-unchanged.md) | 配布物は 1 回だけ作る。GitHub Release は作り直さず、Store に出した実行の成果物をそのまま出す | 受理 |
| [0023](0023-unreadable-settings-are-kept-not-overwritten.md) | 読めなかった設定は上書きしない。未来の版は読み取り専用、壊れた値は退避してから保存する | 受理 |
| [0024](0024-dragging-shows-releasing-saves.md) | 掴んで動かしている間は映すだけ。離したときに 1 回だけ保存する | 受理 |
