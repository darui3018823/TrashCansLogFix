# Trash Cans Log Fix

Minecraft 26.3向けの、ほかのModの小さな問題をまとめて直すFabric Modです。非公式で、各Modの作者とは関係ありません。対象のModが入っていなければ、その修正は何もしません。

## Trash Cans 1.1.3

[Trash Cans](https://modrinth.com/mod/trash-cans)のアイテム用ゴミ箱にある次の2つの問題を直します。

- 自動投入で削除済みアイテムの履歴（6枠）に空欄が入り、本当に捨てたアイテムが押し出される
- その空欄のせいで、保存や同期のたびに次の警告が大量に出る

```text
Serialization errors:
trashcans:item_trash_can_tile ...
  Failed to append value '0 minecraft:air' to list 'deletedItems'
```

原因は、自動投入側からの「0個の投入」を空のアイテムとして履歴に追加してしまうことです。このModは空のアイテムを履歴に入る前に弾きます。後から空になった分も、保存時に飛ばします。

## Jungdab's Turrets 1.0.3

[Jungdab's Turrets](https://modrinth.com/mod/jungdabs-turrets)に次の変更を加えます。

- ファントム、スライム、マグマキューブ、ガスト、シュルカー、ホグリン、エンダードラゴンを敵対モブとして扱う（元は友好モブ扱い）
- タレットのアイテムを染料と一緒にクラフトすると、別の種類に変えられる（赤: スナイパー、青: ベーシック、緑: タンク）

## TacZ Refabricated 0.8.6

[TacZ Refabricated](https://modrinth.com/mod/tacz-refabricated-unofficial-port)の次の問題を直します。

- 専用サーバーでは、ガンスミステーブルなどの作業台にレシピが何も出ない
- 同じ原因で、JEIの読み込み時にTaCZのプラグインがエラーになる
- スコープ付きの銃から持ち替えると、画面に黒い四角が一瞬出る
- 射撃の的の頭が、顔ではなく後頭部になる

作業台のレシピがクライアントへ送られていないことが原因です。このModはFabric APIのレシピ同期を使って送ります。

次の動きも加えます。

- リロードで古いマガジンを外した後に持ち替えると、マガジンが外れたままになる。残っていた弾は手持ちに戻り、薬室の1発だけ撃てる。次のリロードは、新しいマガジンを入れるところから始まる
  - 対応する銃: AK-47、M4A1、HK416D、SCAR-L、SCAR-H、FN FAL、G36K、MK14、QBZ-95、QBZ-191、81式、SKS、SPR-15、MP5A5、UZI、Glock 17、CZ75、P320、MK23、デザートイーグル（2種）、Timeless .50
  - Glock 17に拡張マガジンを付けて、弾を残してリロードするときだけは対象外
  - 外れる時刻と再開する時刻は`src/main/resources/trashcanslogfix.magazines.json`にある（ミリ秒）
- 途中からの再生にはクライアントにもこのModが必要。構えている間の銃の見た目は変わらない
- AK-47を撃ち切った後のリロードで、コッキングの仕方を毎回抽選する。元の右手が50%、左手を下から回すのが25%、上から回すのが25%。時間と音は同じで、クライアントだけで動く

[Traveler's Backpack](https://modrinth.com/mod/travelersbackpack) 11.4.8と一緒に使う場合は、見た目も直します。

- バックパックを背負っていると、背中に表示される銃が埋まって貫通する。外側のポケットに斜めがけし、しゃがんだときもバックパックと一緒に傾ける（腰や胸に付ける銃はそのまま）
- バックパックの道具スロットに入れた銃も、同じように斜めがけで表示する（2丁まで。手持ちの銃もあるときは交差させる）

## Baritone（Meteor版 26.3-SNAPSHOT）

Baritoneの裏の処理が終わらないせいで、ゲームを閉じるのに15秒ほどかかり、最後にクラッシュ扱いになる問題を直します。

## 導入

サーバーの`mods`フォルダに入れます。TacZとBaritoneの修正を使う場合は、クライアントにも同じものを入れます。ほかの修正はサーバーだけで動きます。

## ビルド

```powershell
$env:JAVA_HOME = $env:JAVA25_HOME
./gradlew.bat build
```

生成物は`build/libs/trash-cans-log-fix-26.3.0.11.jar`です。

## ライセンス

[BSD 2-Clause](LICENSE)
