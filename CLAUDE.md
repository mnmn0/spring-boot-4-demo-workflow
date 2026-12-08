# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Repository Structure

This is a monorepo with three sub-projects:

- `app/` — Spring Boot application (Java 25, Spring Boot 4.0.5, Gradle)
- `docs/` — Docusaurus documentation site (Node.js)
- `e2e/` — End-to-end tests (Playwright + TypeScript)

## How work is done here

- Agent workflow comes from the pstack plugin, enabled in `.claude/settings.json`. Start work that needs design or verification with `/pstack:poteto-mode`.
- This repository's own process (issue → spec → approval → TDD → E2E → PR) and its commit and PR formats are in `.claude/rules/development-flow.md`. Where pstack and those rules differ, follow the rules.
- Coding rules are path-scoped files in `.claude/rules/`. Module scaffolding is in `/new-module`, `/add-domain-event`, `/verify-modules`, and the `architecture-guard` skill.

---

## app/ — Commands (run from `app/`)

```sh
./gradlew bootRun          # Start the application
./gradlew build            # Build (compiles + tests + JaCoCo)
./gradlew test             # Run all tests
./gradlew test --tests "app.ninjin.springboottemplate.SomeTest"
./gradlew compileJava      # Compile only (runs NullAway checks)
./gradlew spotlessApply    # コードフォーマットを自動修正
./gradlew spotlessCheck    # フォーマットのチェックのみ（CI で使用）
```

---

## docs/ — Commands (run from `docs/`)

```sh
npm start        # Dev server (hot reload)
npm run build    # Production build
npm run serve    # Serve production build locally
```

Docusaurus 3.9.2 site. Content lives in `docs/docs/` (sidebar) and `docs/blog/`.

---

## e2e/ — Commands (run from `e2e/`)

```sh
npm test                    # Run all tests (headless)
npm run test:headed         # Run with browser visible
npm run test:ui             # Playwright UI mode (debugging)
```

テスト実行前に Spring Boot アプリを起動しておくこと。
