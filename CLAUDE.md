# swaying-lines 后端开发进度

## 项目概述

个人博客后端，Spring Boot 3.4.6 + MyBatis-Plus 3.5.3.1 + MySQL 8.x + Redis + JWT。16 个 API 接口代码全部就绪。

## 技术栈

| 组件 | 版本 | 状态 |
|------|------|------|
| Spring Boot | 3.4.6 | ✅ |
| JDK | 17 | ✅ |
| MyBatis-Plus | 3.5.5 | ✅ |
| MySQL | 8.x | ✅ |
| Redis | — | ✅ |
| JWT | jjwt 0.12.6 | ✅ |
| 验证码 | EasyCaptcha 1.6.2 | ✅ |
| 拼音 | TinyPinyin 2.0.3.RELEASE | ✅ |
| 工具 | Hutool 5.8.34, Lombok | ✅ |
| OSS | 阿里云 OSS SDK | ✅ |
| AI | DeepSeek API（OpenAI 兼容） | ✅ |

---

## 接口清单（16 个全部就绪）

### 文章模块
| 方法 | 路径 | 说明 | 状态 |
|------|------|------|------|
| GET | /api/posts | 文章列表（分页 + 标签筛选） | ✅ |
| GET | /api/posts/{slug} | 文章详情（含 prev/next） | ✅ |
| GET | /api/posts/tags | 所有标签去重 | ✅ |
| POST | /api/posts/{slug}/view | 阅读计数 +1 | ✅ |
| GET | /api/stats | 站点统计 | ✅ |

### 评论模块
| 方法 | 路径 | 说明 | 状态 |
|------|------|------|------|
| GET | /api/posts/{slug}/comments | 评论列表 | ✅ |
| POST | /api/posts/{slug}/comments | 提交评论（验证码暂时关闭） | ⚠️ |
| POST | /api/comments/{id}/like | 点赞评论（IP 去重） | ✅ |

### 验证码模块
| 方法 | 路径 | 说明 | 状态 |
|------|------|------|------|
| GET | /api/captcha | 获取验证码 | ✅ |
| POST | /api/captcha/verify | 校验验证码 | ✅ |

### 管理后台模块
| 方法 | 路径 | 认证 | 说明 | 状态 |
|------|------|------|------|------|
| POST | /api/admin/login | 否 | 管理员登录 | ✅ |
| POST | /api/admin/posts | 是 | 新建文章 | ✅ |
| PUT | /api/admin/posts/{slug} | 是 | 更新文章 | ✅ |
| DELETE | /api/admin/posts/{slug} | 是 | 删除文章 | ✅ |
| POST | /api/admin/upload | 是 | 图片上传 | ✅ |

### AI 模块
| 方法 | 路径 | 说明 | 状态 |
|------|------|------|------|
| POST | /api/ai/chat | AI 对话（转发 DeepSeek） | ✅ |

---

## 已知问题

- [ ] 评论验证码校验暂时注释（`CommentServiceImpl:49`），前端显示有问题，后续修复
- [ ] `application.yaml` 中 OSS access-key/secret-key 明文存储，生产环境需改为环境变量

---

## 项目结构

```
src/main/java/com/kisssheep/backend/
├── BackendApplication.java
├── common/
│   ├── Result.java                      # 统一响应 {data, message}
│   ├── GlobalExceptionHandler.java      # 全局异常处理
│   ├── config/
│   │   ├── MybatisPlusConfig.java       # 分页插件
│   │   ├── SecurityConfig.java          # Spring Security + JWT
│   │   ├── CorsConfig.java              # CORS 跨域
│   │   └── WebMvcConfig.java            # 静态资源映射
│   ├── dto/
│   │   ├── PageResult.java              # 分页响应
│   │   ├── PostDto.java                 # 文章表单
│   │   ├── CommentDto.java              # 评论表单
│   │   ├── LoginDto.java                # 登录表单
│   │   └── AiChatRequest.java           # AI 请求
│   ├── entity/
│   │   ├── Post.java                    # posts 表
│   │   ├── Comment.java                 # comments 表
│   │   └── StorageProperties.java       # 存储配置
│   ├── exception/
│   │   └── BadRequestException.java     # 业务异常
│   ├── security/
│   │   ├── JwtTokenProvider.java        # JWT 生成/校验
│   │   └── JwtAuthenticationFilter.java # JWT 过滤器
│   ├── util/
│   │   └── SlugUtil.java                # 中文→拼音 slug
│   └── vo/
│       ├── PostVo.java                  # 文章详情 VO
│       ├── StatsDataVo.java             # 统计 VO
│       └── LoginVo.java                 # 登录 VO
├── controller/
│   ├── PostController.java
│   ├── CommentController.java
│   ├── CaptchaController.java
│   ├── StatsController.java
│   ├── AdminController.java
│   └── AiChatController.java
├── mapper/
│   ├── PostMapper.java
│   └── CommentMapper.java
├── service/
│   ├── PostService.java
│   ├── CommentService.java
│   ├── CaptchaService.java
│   ├── AdminService.java
│   └── AiChatService.java
│   └── serviceimpl/
│       ├── PostServiceImpl.java
│       ├── CommentServiceImpl.java
│       ├── CaptchaServiceImpl.java
│       ├── AdminServiceImpl.java
│       └── AiChatServiceImpl.java
└── storage/
    ├── FileStorageService.java           # 存储接口
    ├── FileStorageFactory.java           # 工厂类
    ├── LocalStorageServiceImpl.java      # 本地存储
    └── OssStorageServiceImpl.java        # 阿里云 OSS
```

---

## 下一步

1. `mvn compile` 编译验证
2. 启动后端，Postman/curl 逐接口测试
3. 前端联调
4. 修复验证码前端显示问题

## 关键经验

- `@Autowired` vs `new`：new 的对象 Spring 不参与，依赖全部为 null
- `DelegatingPasswordEncoder` 靠前缀识别编码器，密码必须带 `{noop}` / `{bcrypt}` 等前缀
- `Result<T>` 的 T 就是前端 `res.data.data` 的类型
- `&&` 短路从左到右，null 判断必须在前
- 标签用 `String.join(",")` 而非 `Arrays.toString()`（后者带中括号）
- `updateById` 需要主键 id，按 slug 更新需先用 wrapper 查 id
- `context-path: /api` 后，SecurityConfig 里路径不要带 `/api` 前缀
