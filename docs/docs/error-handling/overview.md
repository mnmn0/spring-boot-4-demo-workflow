---
sidebar_position: 1
---

# エラーハンドリング設計

## 例外クラス体系

```mermaid
classDiagram
    RuntimeException <|-- AppException
    AppException <|-- ResourceNotFoundException
    AppException <|-- ConflictException
    AppException <|-- ForbiddenException

    class AppException {
        +String errorCode
        +HttpStatus status
    }
    class ResourceNotFoundException {
        +HttpStatus status = 404
    }
    class ConflictException {
        +HttpStatus status = 409
    }
    class ForbiddenException {
        +HttpStatus status = 403
    }
```

## 例外ハンドリングフロー

```mermaid
flowchart TD
    E[例外発生]
    GEH["@RestControllerAdvice\nGlobalExceptionHandler"]
    R[エラーレスポンス返却]

    E --> GEH
    GEH --> |AppException| A["status = exception.status\nレスポンス生成"]
    GEH --> |MethodArgumentNotValidException| B["400 Bad Request\nフィールドエラー一覧"]
    GEH --> |ConstraintViolationException| C["400 Bad Request\nバリデーションエラー"]
    GEH --> |その他| D["500 Internal Server Error\nスタックトレースは含めない"]
    A & B & C & D --> R
```

## エラーコード一覧

| エラーコード | HTTPステータス | 説明 |
|---|---|---|
| `E001` | 404 | リソースが見つからない |
| `E002` | 409 | 重複登録 |
| `E003` | 403 | 操作権限なし |
| `E400` | 400 | バリデーションエラー |
| `E500` | 500 | 予期しないサーバーエラー |

## エラーメッセージ管理

バリデーションメッセージは `src/main/resources/ValidationMessages.properties` に集約する。

```properties
user.username.required=ユーザー名は必須です
user.username.size=ユーザー名は1文字以上100文字以内で入力してください
```
