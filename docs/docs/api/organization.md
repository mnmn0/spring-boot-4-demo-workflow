---
sidebar_position: 2
---

# 組織管理画面

現在の実装は Thymeleaf による画面（`@Controller`）です。以下は画面が内部的に処理するエンドポイントの仕様です。

## 部署管理（`/departments`）

### 部署一覧取得

```
GET /api/departments
```

**レスポンス** `200 OK`

```json
[
  {
    "id": 1,
    "name": "本社",
    "parentDepartmentId": null,
    "path": "/1/",
    "depth": 1,
    "createdAt": "2026-03-22T10:00:00+09:00",
    "updatedAt": "2026-03-22T10:00:00+09:00"
  },
  {
    "id": 2,
    "name": "営業部",
    "parentDepartmentId": 1,
    "path": "/1/2/",
    "depth": 2,
    "createdAt": "2026-03-22T10:00:00+09:00",
    "updatedAt": "2026-03-22T10:00:00+09:00"
  }
]
```

### 部署取得

```
GET /api/departments/{id}
```

**レスポンス** `200 OK` / `404 Not Found`

```json
{
  "id": 1,
  "name": "本社",
  "parentDepartmentId": null,
  "path": "/1/",
  "depth": 1,
  "createdAt": "2026-03-22T10:00:00+09:00",
  "updatedAt": "2026-03-22T10:00:00+09:00"
}
```

### 部署登録

```
POST /api/departments
```

**リクエスト**

```json
{
  "name": "営業部",
  "parentDepartmentId": 1
}
```

- `parentDepartmentId` は省略可（ルート部署の場合）

**レスポンス** `201 Created`

```json
{
  "id": 2,
  "name": "営業部",
  "parentDepartmentId": 1,
  "path": "/1/2/",
  "depth": 2,
  "createdAt": "2026-03-22T10:00:00+09:00",
  "updatedAt": "2026-03-22T10:00:00+09:00"
}
```

**エラー**

| ステータス | 条件 |
|---|---|
| `400 Bad Request` | 名前が空、階層が10を超える |
| `404 Not Found` | 指定した親部署が存在しない |

### 部署更新

```
PUT /api/departments/{id}
```

**リクエスト**

```json
{
  "name": "営業本部",
  "parentDepartmentId": 1
}
```

**レスポンス** `200 OK`

**エラー**

| ステータス | 条件 |
|---|---|
| `400 Bad Request` | 名前が空、循環参照、階層が10を超える |
| `404 Not Found` | 部署または親部署が存在しない |

### 部署削除

```
DELETE /api/departments/{id}
```

**レスポンス** `204 No Content`

**エラー**

| ステータス | 条件 |
|---|---|
| `400 Bad Request` | 子部署が存在する |
| `404 Not Found` | 部署が存在しない |

### 組織ツリー取得

```
GET /api/departments/tree
```

**レスポンス** `200 OK`

```json
[
  {
    "id": 1,
    "name": "本社",
    "depth": 1,
    "children": [
      {
        "id": 2,
        "name": "営業部",
        "depth": 2,
        "children": [
          {
            "id": 4,
            "name": "営業1課",
            "depth": 3,
            "children": []
          }
        ]
      },
      {
        "id": 3,
        "name": "開発部",
        "depth": 2,
        "children": []
      }
    ]
  }
]
```

### 上位部署取得

```
GET /api/departments/{id}/ancestors
```

指定した部署の祖先を、ルートから順に返す。

**レスポンス** `200 OK`

```json
[
  {
    "id": 1,
    "name": "本社",
    "depth": 1
  },
  {
    "id": 2,
    "name": "営業部",
    "depth": 2
  }
]
```

---

## 役職 API

### 役職一覧取得

```
GET /api/positions
```

**レスポンス** `200 OK`

```json
[
  {
    "id": 1,
    "name": "社長",
    "level": 1,
    "createdAt": "2026-03-22T10:00:00+09:00",
    "updatedAt": "2026-03-22T10:00:00+09:00"
  },
  {
    "id": 2,
    "name": "部長",
    "level": 2,
    "createdAt": "2026-03-22T10:00:00+09:00",
    "updatedAt": "2026-03-22T10:00:00+09:00"
  }
]
```

### 役職取得

```
GET /api/positions/{id}
```

**レスポンス** `200 OK` / `404 Not Found`

### 役職登録

```
POST /api/positions
```

**リクエスト**

```json
{
  "name": "課長",
  "level": 3
}
```

**レスポンス** `201 Created`

### 役職更新

```
PUT /api/positions/{id}
```

**リクエスト**

```json
{
  "name": "課長補佐",
  "level": 3
}
```

**レスポンス** `200 OK`

### 役職削除

```
DELETE /api/positions/{id}
```

**レスポンス** `204 No Content`

**エラー**

| ステータス | 条件 |
|---|---|
| `404 Not Found` | 役職が存在しない |
