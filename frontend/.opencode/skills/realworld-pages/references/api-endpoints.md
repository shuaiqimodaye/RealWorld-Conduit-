# RealWorld API 端点参考

Base URL: `https://api.realworld.show/api`

所有请求头需要包含（除公开端点外）：
```
Authorization: Token <jwt_token>
```

## 认证

### 登录
```
POST /api/users/login
Content-Type: application/json

Request:
{
  "user": {
    "email": "jake@jake.jake",
    "password": "jakejake"
  }
}

Response:
{
  "user": {
    "email": "jake@jake.jake",
    "username": "jake",
    "bio": "I work at statefarm",
    "image": "https://i.stack.imgur.com/xHWG8.jpg",
    "token": "jwt.token.here"
  }
}
```

### 注册
```
POST /api/users

Request:
{
  "user": {
    "username": "Jacob",
    "email": "jake@jake.jake",
    "password": "jakejake"
  }
}

Response: 同登录格式
```

## 用户

### 获取当前用户
```
GET /api/user
Authentication required

Response:
{
  "user": { ... }
}
```

### 更新用户
```
PUT /api/user

Request:
{
  "user": {
    "email": "jake@jake.jake",
    "bio": "I like to skateboard",
    "image": "https://i.stack.imgur.com/xHWG8.jpg"
  }
}

Response:
{
  "user": { ... }
}

可选字段: email, username, password, image, bio
```

## 用户资料

### 获取资料
```
GET /api/profiles/:username
Authentication optional

Response:
{
  "profile": {
    "username": "jake",
    "bio": "I work at statefarm",
    "image": "https://i.stack.imgur.com/xHWG8.jpg",
    "following": false
  }
}
```

### 关注用户
```
POST /api/profiles/:username/follow
Authentication required

Response: 同获取资料格式
```

### 取消关注
```
DELETE /api/profiles/:username/follow
Authentication required

Response: 同获取资料格式
```

## 文章

### 获取文章列表
```
GET /api/articles
Authentication optional

Query Parameters:
- tag: 按标签过滤 ?tag=AngularJS
- author: 按作者过滤 ?author=jake
- favorited: 按收藏者过滤 ?favorited=jake
- limit: 每页数量 ?limit=20 (默认20)
- offset: 偏移量 ?offset=0 (默认0)

Response:
{
  "articles": [
    {
      "slug": "how-to-train-your-dragon",
      "title": "How to train your dragon",
      "description": "Ever wonder how?",
      "body": "You have to believe",
      "tagList": ["reactjs", "angularjs"],
      "createdAt": "2023-09-05T02:12:11.000Z",
      "updatedAt": "2023-09-05T02:12:11.000Z",
      "favorited": false,
      "favoritesCount": 1,
      "author": {
        "username": "jake",
        "bio": "I work at statefarm",
        "image": "https://i.stack.imgur.com/xHWG8.jpg",
        "following": false
      }
    }
  ],
  "articlesCount": 1
}
```

### 获取关注者文章
```
GET /api/articles/feed
Authentication required

Query Parameters: limit, offset

Response: 同文章列表格式
```

### 获取单篇文章
```
GET /api/articles/:slug
Authentication optional

Response:
{
  "article": { ... }
}
```

### 创建文章
```
POST /api/articles
Authentication required

Request:
{
  "article": {
    "title": "How to train your dragon",
    "description": "Ever wonder how?",
    "body": "You have to believe",
    "tagList": ["reactjs", "angularjs", "dragons"]
  }
}

必填: title, description, body
可选: tagList

Response:
{
  "article": { ... }
}
```

### 更新文章
```
PUT /api/articles/:slug
Authentication required (仅作者可更新)

Request:
{
  "article": {
    "title": "Did you train your dragon?"
  }
}

可选: title, description, body
注意: 修改 title 会同时更新 slug

Response:
{
  "article": { ... }
}
```

### 删除文章
```
DELETE /api/articles/:slug
Authentication required (仅作者可删除)

Response: 204 No Content
```

## 收藏

### 收藏文章
```
POST /api/articles/:slug/favorite
Authentication required

Response:
{
  "article": { ... }  // 更新了 favoritesCount 和 favorited
}
```

### 取消收藏
```
DELETE /api/articles/:slug/favorite
Authentication required

Response:
{
  "article": { ... }
}
```

## 评论

### 获取评论列表
```
GET /api/articles/:slug/comments
Authentication optional

Response:
{
  "comments": [
    {
      "id": 1,
      "body": "His name was my name too.",
      "createdAt": "2023-09-05T02:12:11.000Z",
      "updatedAt": "2023-09-05T02:12:11.000Z",
      "author": {
        "username": "jake",
        "bio": "I work at statefarm",
        "image": "https://i.stack.imgur.com/xHWG8.jpg",
        "following": false
      }
    }
  ]
}
```

### 添加评论
```
POST /api/articles/:slug/comments
Authentication required

Request:
{
  "comment": {
    "body": "His name was my name too."
  }
}

必填: body

Response:
{
  "comment": { ... }
}
```

### 删除评论
```
DELETE /api/articles/:slug/comments/:id
Authentication required (仅评论者可删除)

Response: 204 No Content
```

## 标签

### 获取标签列表
```
GET /api/tags
Authentication optional

Response:
{
  "tags": ["reactjs", "angularjs", "dragons"]
}
```

## 错误响应格式

```
{
  "errors": {
    "body": ["错误信息数组"]
  }
}
```
