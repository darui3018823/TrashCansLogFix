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

## 導入

サーバーの`mods`フォルダに入れます。どの修正もサーバー側で動くので、クライアントには不要です。

## ビルド

```powershell
$env:JAVA_HOME = $env:JAVA25_HOME
./gradlew.bat build
```

生成物は`build/libs/trash-cans-log-fix-26.3.0.2.jar`です。

## ライセンス

[BSD 2-Clause](LICENSE)
