# Trash Cans Log Fix

Minecraft 26.3向けの小さなFabric Modです。[Trash Cans](https://modrinth.com/mod/trash-cans) 1.1.3のアイテム用ゴミ箱にある次の2つの問題を直します。

- 自動投入で削除済みアイテムの履歴（6枠）に空欄が入り、本当に捨てたアイテムが押し出される
- その空欄のせいで、保存や同期のたびに次の警告が大量に出る

```text
Serialization errors:
trashcans:item_trash_can_tile ...
  Failed to append value '0 minecraft:air' to list 'deletedItems'
```

原因は、自動投入側からの「0個の投入」を空のアイテムとして履歴に追加してしまうことです。このModは空のアイテムを履歴に入る前に弾きます。後から空になった分も、保存時に飛ばします。

Trash Cans側で直ったら、このModは外してください。

## 導入

`mods`フォルダにTrash Cansと一緒に入れます。警告はサーバー側で出るので、サーバーだけで構いません。

## ビルド

```powershell
$env:JAVA_HOME = $env:JAVA25_HOME
./gradlew.bat build
```

生成物は`build/libs/trash-cans-log-fix-26.3.0.1.jar`です。

## ライセンス

[BSD 2-Clause](LICENSE)
