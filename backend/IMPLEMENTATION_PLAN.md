# Realworld 后端实现完成状态

## 已完成模块

### 1. 用户认证 (已完成)
- [x] POST /api/users - 注册
- [x] POST /api/users/login - 登录
- [x] GET /api/user - 获取当前用户
- [x] PUT /api/user - 更新用户信息

### 2. 个人资料 (已完成)
- [x] GET /api/profiles/:username - 获取用户资料
- [x] POST /api/profiles/:username/follow - 关注用户
- [x] DELETE /api/profiles/:username/follow - 取消关注

### 3. 文章管理 (已完成)
- [x] GET /api/articles - 文章列表（支持 tag/author/favorited 筛选）
- [x] GET /api/articles/feed - 关注用户的文章流
- [x] GET /api/articles/:slug - 获取单篇文章
- [x] POST /api/articles - 创建文章
- [x] PUT /api/articles/:slug - 更新文章
- [x] DELETE /api/articles/:slug - 删除文章

### 4. 收藏功能 (已完成)
- [x] POST /api/articles/:slug/favorite - 收藏文章
- [x] DELETE /api/articles/:slug/favorite - 取消收藏

### 5. 评论管理 (已完成)
- [x] GET /api/articles/:slug/comments - 获取评论
- [x] POST /api/articles/:slug/comments - 添加评论
- [x] DELETE /api/articles/:slug/comments/:id - 删除评论

### 6. 标签管理 (已完成)
- [x] GET /api/tags - 获取所有标签

## 技术栈

- **框架**: Spring Boot 3.5.12
- **语言**: Java 17
- **构建**: Maven
- **数据库**: H2 (内存)
- **ORM**: JPA/Hibernate
- **安全**: Spring Security + JWT (JJWT 0.12.6)
- **验证**: Spring Validation

## 项目结构

```
backend/
├── pom.xml
└── src/main/java/cn/edu/xcc/it/realworld/
    ├── RealworldApplication.java
    ├── config/
    │   ├── SecurityConfig.java
    │   ├── JwtAuthenticationFilter.java
    │   └── JwtUtils.java
    ├── controller/
    │   ├── AuthController.java
    │   ├── ProfileController.java
    │   ├── ArticleController.java
    │   └── TagController.java
    ├── dto/
    │   ├── LoginRequest.java / RegisterRequest.java / UpdateUserRequest.java
    │   ├── UserResponse.java / ProfileResponse.java
    │   ├── CreateArticleRequest.java / UpdateArticleRequest.java
    │   ├── SingleArticleResponse.java / MultipleArticlesResponse.java
    │   ├── CommentRequest.java
    │   ├── SingleCommentResponse.java / MultipleCommentsResponse.java
    │   └── TagsResponse.java
    ├── entity/
    │   ├── User.java
    │   ├── Article.java
    │   ├── ArticleTag.java
    │   ├── Comment.java
    │   ├── Tag.java
    │   ├── Follow.java
    │   └── Favorite.java
    ├── exception/
    │   ├── GlobalExceptionHandler.java
    │   ├── NotFoundException.java
    │   ├── UnauthorizedException.java
    │   └── ConflictException.java
    ├── repository/
    │   ├── UserRepository.java
    │   ├── ArticleRepository.java
    │   ├── ArticleTagRepository.java
    │   ├── CommentRepository.java
    │   ├── TagRepository.java
    │   ├── FollowRepository.java
    │   └── FavoriteRepository.java
    └── service/
        ├── AuthService.java
        ├── UserService.java
        ├── ProfileService.java
        ├── ArticleService.java
        ├── CommentService.java
        └── TagService.java
```

## 快速启动

```bash
mvn spring-boot:run
# 服务运行于 http://localhost:8080
```
