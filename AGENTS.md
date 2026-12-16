> **English summary:** Instructions for AI coding agents working in this repository.
> Java Swing Tips explains GUI programming tips with small Java Swing applications and their source code (`examples/<Name>/src/java/example/MainPanel.java`, article in `examples/<Name>/index.wiki`).
> Reply in the user's language (Japanese by default). Write code comments in English, or in both Japanese and English when asked. Write articles in both Japanese and English.
> Pass commit messages with `git commit -F <file>` and do not start any line with `@`.
> A Claude Code hook (`.claude/hooks/java-check.sh`) runs `ant clean compile pmd checkstyle` for the edited example when `jq` and `ant` are on `PATH`; the `/refactor-example <Name>` skill debugs and refactors one example and syncs its `index.wiki`.

# Project Overview
- ソースコード付きの小さなJava Swingアプリケーションを例にしてGUIプログラム作成のコツなどを紹介、解説するプロジェクト

# 言語
- 回答はユーザーの言語に合わせること(既定は日本語)
- ソースコード中のコメントは基本は英語、指示がある場合は日本語、英語を併記すること
- 解説記事は日本語、英語を併記すること

## Git
- コミットメッセージは `git commit -F <file>` で渡す(`-m` とヒアドキュメントの組み合わせは使わない)
- コミットメッセージに Javadoc タグ等の `@` 始まりの行を含めない

## Claude Code
- `.claude/hooks/java-check.sh`: `examples/` 配下の `*.java` を編集すると、そのサンプルに対して `ant clean compile pmd checkstyle "-Dbasedir=examples/<Name>"` を実行する(`jq`、`ant` が `PATH` に無い環境では何もしない。PMD と Checkstyle は環境変数 `PMD_HOME`、`CHECKSTYLE_HOME` が無いとスキップされる)
- `.claude/skills/refactor-example`: `/refactor-example <Name>` でサンプルのデバッグ、リファクタリング、`index.wiki` の同期を行う
- 個人用の設定は `.claude/settings.local.json`、個人用の指示は `~/.claude/CLAUDE.md` に置く(リポジトリに `CLAUDE.md` や `CLAUDE.local.md` を置くと `AGENTS.md` が読まれなくなる)
