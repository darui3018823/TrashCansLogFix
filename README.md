# Trash Cans Log Fix

Minecraft 26.3向けの小さなFabric Modです。[Trash Cans](https://modrinth.com/mod/trash-cans) 1.1.3のアイテム用ゴミ箱が、保存や同期のたびに次の警告を大量に出すのを止めます。

```text
Serialization errors:
trashcans:item_trash_can_tile ...
  Failed to append value '0 minecraft:air' to list 'deletedItems'
```

原因は、削除済みアイテムの履歴にある空欄まで保存しようとすることです。空欄は元々保存に失敗して捨てられているため、このModで先に飛ばしても保存される内容は変わりません。

Trash Cans側で直ったら、このModは外してください。

## 導入

`mods`フォルダにTrash Cansと一緒に入れます。警告はサーバー側で出るので、サーバーだけで構いません。

## ビルド

```powershell
$env:JAVA_HOME = $env:JAVA25_HOME
./gradlew.bat build
```

生成物は`build/libs/trash-cans-log-fix-26.3.0.0.jar`です。
