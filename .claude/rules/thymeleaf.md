---
paths:
  - "app/src/main/resources/templates/**"
  - "app/src/main/java/**/adapter/in/web/**"
---

# Thymeleaf テンプレートルール

## th タグの使用

- フォームには `th:action` を使用し、CSRF トークンを自動注入させる
- リンクには `th:href="@{/path}"` を使用する
- テキスト表示は `th:text` を使用し、XSS を防止する
- 条件分岐は `th:if` / `th:unless` を使用する
- ループは `th:each` を使用する
- 動的な属性値は `th:data-*` で設定し、`onclick` 等のイベントハンドラ内で直接 Thymeleaf 変数を使わない
- Thymeleaf パーサーレベルコメント（`<!--/* */-->`）は使用しない。通常の HTML コメント（`<!-- -->`）を使う

## CSRF トークン

- `th:action` を使うフォームには自動で CSRF トークンが挿入される
- JavaScript で動的に `action` を変更するフォームは、`<meta>` タグから CSRF トークンを取得して注入する

```html
<!-- head フラグメント内 -->
<meta name="_csrf" th:content="${_csrf.token}" />
<meta name="_csrf_parameter" th:content="${_csrf.parameterName}" />
```

```javascript
// ページ読み込み時に全フォームに CSRF を注入
(function() {
  const csrfParam = document.querySelector('meta[name="_csrf_parameter"]').content;
  const csrfToken = document.querySelector('meta[name="_csrf"]').content;
  document.querySelectorAll('form[method="post"]').forEach(function(form) {
    if (!form.querySelector('input[name="' + csrfParam + '"]')) {
      const input = document.createElement('input');
      input.type = 'hidden';
      input.name = csrfParam;
      input.value = csrfToken;
      form.prepend(input);
    }
  });
})();
```

## フラグメント

- 共通レイアウト要素（head, sidebar, topbar, alerts）は `fragments/layout.html` にフラグメント化する
- フラグメントの呼び出しは `th:replace` を使用する
- 新しい画面を作る際は既存のフラグメントを再利用する

## Controller パターン（PRG）

- CRUD 画面は `@Controller`（`@RestController` ではない）で実装する
- POST 処理後は `redirect:` でリダイレクトする（PRG: Post → Redirect → Get）
- 成功/エラーメッセージは `RedirectAttributes.addFlashAttribute()` で渡す
- テンプレートでは `${success}` / `${error}` でフラッシュメッセージを表示する

```java
@PostMapping
String create(@RequestParam String name, RedirectAttributes redirectAttributes) {
    useCase.create(name);
    redirectAttributes.addFlashAttribute("success", "作成しました");
    return "redirect:/items";
}
```

## モーダル

- 追加・編集で同じモーダルを再利用する（JavaScript で title と action を切り替え）
- モーダルの表示/非表示は `style.display` で制御する
- 削除は `confirm()` で確認後にフォーム POST する

## JavaScript

- 変数宣言には `const` / `let` を使う（`var` は使わない）
- Thymeleaf の変数を JavaScript に渡す場合は `data-*` 属性または `<meta>` タグを経由する
