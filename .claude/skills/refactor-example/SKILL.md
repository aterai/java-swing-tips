---
name: refactor-example
description: examples/<Name> のサンプルをデバッグ・リファクタリングし、静的解析の警告を0件にして index.wiki のソースコード、日本語解説、英訳を同期する。「<Name> をデバッグ、リファクタリングして」のように examples 配下のサンプル名を指定して依頼されたときに使う。
argument-hint: <ExampleName>
---

> **English summary:** Debug and refactor `examples/<Name>`: fix bugs or simplify the algorithm without changing behavior, check naming, run `ant clean compile pmd checkstyle "-Dbasedir=examples/<Name>"` until PMD and Checkstyle report zero warnings (or suppress them where a fix is inappropriate), copy the changed code into the `#code{{...}}` blocks of `index.wiki`, update the Japanese description, add or check the English `#en{{...}}` translations, then report the changes. Do not commit unless asked.

# examples/$ARGUMENTS のデバッグ、リファクタリング

対象ディレクトリ: `examples/$ARGUMENTS`(引数が空、または該当ディレクトリが存在しない場合は作業せずにサンプル名を確認する)

`src/java/**/*.java` と `index.wiki` を対象とし、`*.java~` などのバックアップファイルは無視する。
以下を順に実行すること。

## 1. バグ修正とアルゴリズム改善
- ソースコードを調査し、バグ、または現状より効率のよいアルゴリズムや簡単な実装方法などを発見したら変更する
- 変更は動作を維持したまま行い、意図が分かりにくい箇所には英語のコメントを付ける

## 2. 命名チェック
- クラス名、メソッド名、フィールド名、ローカル変数名などがJavaの慣例に従い、英語として違和感のない名前になっているかチェックして修正する

## 3. 静的解析
- 次のコマンドで静的解析し、警告が0件になるまで修正、または修正が不適切な場合は `@SuppressWarnings("PMD.xxx")` などで抑制する

```
ant clean compile pmd checkstyle "-Dbasedir=examples/$ARGUMENTS"
```

- 修正、または抑制でコンパイルエラーが発生しないことを確認し、PMD と Checkstyle の出力で静的解析の警告が0件になったことを再確認する

## 4. index.wiki のソースコードと解説の更新
- 手順1〜3のソースコード修正を `index.wiki` 内の対応する `#code{{...}}` / `#code(link){{...}}` ブロックに反映する(ブロック内のコードは `MainPanel.java` などの実コードと一致させる)
- 修正内容に合わせて `* Description` の解説(日本語)も更新する。実装と食い違う記述や古くなった記述は修正、削除する

## 5. 英訳の追加とチェック
- `* Summary` と `* Description` に `#en{{...}}` ブロックがなければ追加し、未翻訳なら英訳する
  - `#en{{...}}` ブロックは「日本語の説明 → `#en{{...}}` → `#code{{...}}`」の順に配置する。対応する日本語の直後、`#code` ブロックより前に置き、`#code` の後ろに `#en` や未翻訳の日本語を残さない
  - Description が「日本語 → `#code`」のまとまりを複数含む場合は、まとまりごとに「日本語 → `#en` → `#code`」とする(英訳を末尾の `#en` 一つにまとめない)
  - Description の日本語箇条書き `-`, `--`, `---` は、英訳では `-` と4スペースずつのインデントで表現する(`----`は生成を禁止する)
  - wiki リンク `[[日本語タイトル>Swing/Xxx]]` は後処理でその記事の `title-en`に自動置換するので日本語タイトルのままで構わない
  - キー表記 `KBD{Enter}` は英訳でもそのまま `KBD{Enter}` を残すか、`<kbd>Enter</kbd>` に変換する(例: 「`KBD{Enter}`キー」→ `the KBD{Enter} key` または `the <kbd>Enter</kbd> key`)。`KBD{↑}` などの記号は `<kbd>Up</kbd>` のように英語のキー名にしてもよい。`` `Enter` `` のようなコード表記には変換しない
- Frontmatter の `title-en`、`summary-en` や既存の英訳が日本語の内容と一致し、英語として違和感がないかチェックして修正する
- `description` / `summary-ja` と Summary 本文の日本語が一致しているかも確認する

## 6. 報告
- 変更点(バグ修正、改善、名前変更、警告の修正/抑制、wiki 更新)を簡潔にまとめて報告する
- コミットは指示がない限り行わない。指示された場合は `git commit -F <file>` を使い、メッセージは英語で一行目に `fix:` / `refactor:` / `docs:` などの接頭辞 + `$ARGUMENTS` + メインの要約、三行目から残りの要約を箇条書きで記述する
