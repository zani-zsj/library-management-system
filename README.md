# 图书管理系统 - BookManager

基于 Vue 3 + Spring Boot + MySQL 的图书借阅管理系统。

## 技术栈

### 前端
- Vue 3 (Composition API)
- Element Plus 组件库
- Vue Router 路由管理
- Pinia 状态管理
- Axios HTTP 请求
- Vite 构建工具

### 后端
- Spring Boot 3.4.1
- MyBatis-Plus 3.5.5
- Lombok
- MySQL 8.0+

## 项目结构

```
图书管理系统/
├── sql/
│   ├── schema.sql              # 数据库建表脚本
│   └── create_tables.sql       # 创建表脚本
├── screenshots/                # 功能演示截图
├── backend/                    # Spring Boot 后端
│   ├── pom.xml                 # Maven 依赖配置
│   └── src/main/
│       ├── java/com/bookmanager/
│       │   ├── BookManagerApplication.java   # 启动类
│       │   ├── config/                        # 配置类
│       │   ├── controller/                    # REST API 控制器
│       │   ├── service/                       # 业务逻辑层
│       │   ├── mapper/                        # 数据访问层
│       │   ├── entity/                        # 实体类
│       │   ├── dto/                           # 数据传输对象
│       │   └── common/                        # 公共类
│       └── resources/application.yml          # 应用配置
├── frontend/                   # Vue 3 前端
│   ├── package.json            # 前端依赖
│   ├── vite.config.js          # Vite 配置
│   ├── index.html
│   └── src/
│       ├── main.js             # 入口文件
│       ├── App.vue             # 根组件
│       ├── router/index.js     # 路由配置
│       ├── api/index.js        # API 封装（含拦截器）
│       ├── stores/             # Pinia 状态管理
│       ├── views/              # 页面组件
│       ├── components/         # 公共组件
│       ├── layout/             # 布局组件
│       └── styles/             # 全局样式
└── README.md                   # 启动说明
```

## 数据库设计

### 数据库信息
- 数据库名：book_db
- 用户名：root
- 密码：1127
- 端口：3306

### 表结构

#### categories（分类表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| name | VARCHAR(50) | 分类名称 |
| create_time | DATETIME | 创建时间 |

#### books（图书表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| name | VARCHAR(100) | 图书名称 |
| author | VARCHAR(50) | 作者 |
| category_id | BIGINT | 分类ID（外键） |
| cover_url | VARCHAR(255) | 封面图片链接 |
| status | TINYINT | 状态：0-在库，1-已借出 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### borrow_records（借阅记录表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| book_id | BIGINT | 图书ID（外键） |
| user_phone | VARCHAR(20) | 用户手机号 |
| borrow_time | DATETIME | 借阅时间 |
| return_time | DATETIME | 归还时间 |

## 功能列表

### 分类管理
- 获取所有分类列表
- 新增图书分类
- 更新图书分类
- 删除图书分类

### 图书管理（CRUD）
- 图书列表展示（分页）
- 按书名/作者搜索
- 按分类筛选
- 新增图书（表单对话框）
- 编辑图书（表单对话框）
- 删除图书（二次确认弹窗）

### 借阅与归还
- 借阅：输入用户手机号借阅在库图书
- 归还：一键归还已借出图书

### 借阅记录
- 查看所有借阅记录
- 按手机号搜索记录
- 删除借阅记录

## 启动说明

### 1. 创建数据库

使用 MySQL 客户端执行以下命令：

```bash
mysql -u root -p1127 < sql/schema.sql
```

或手动导入 `sql/schema.sql` 文件。

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端服务将在 `http://localhost:5173` 启动。

## API 接口

### 分类接口
- `GET /api/categories` - 获取所有分类
- `POST /api/categories` - 新增分类
- `PUT /api/categories/{id}` - 更新分类
- `DELETE /api/categories/{id}` - 删除分类

### 图书接口
- `GET /api/books` - 获取图书列表（分页，支持 keyword 和 categoryId 参数）
- `GET /api/books/{id}` - 获取图书详情
- `POST /api/books` - 新增图书
- `PUT /api/books/{id}` - 更新图书
- `DELETE /api/books/{id}` - 删除图书

### 借阅记录接口
- `POST /api/borrow` - 借阅图书
- `PUT /api/borrow/{bookId}/return` - 归还图书
- `GET /api/borrow/records` - 获取借阅记录（支持 userPhone 参数）
- `DELETE /api/borrow/records/{id}` - 删除借阅记录

## 功能演示截图

以下是需要截图的页面列表：

| 序号 | 页面名称 | 截图说明 | 文件命名建议 |
|------|----------|----------|--------------|
| 1 | 图书列表页 | 展示图书列表、统计卡片、搜索框、分页 | books_list.png |
| 2 | 新增图书 | 新增图书表单对话框 | add_book.png |
| 3 | 编辑图书 | 编辑图书表单对话框 | edit_book.png |
| 4 | 删除确认 | 删除图书二次确认弹窗 | delete_confirm.png |
| 5 | 搜索结果 | 按书名/作者搜索后的结果 | search_result.png |
| 6 | 分类筛选 | 按分类筛选图书 | category_filter.png |
| 7 | 借阅功能 | 借阅图书对话框 | borrow_book.png |
| 8 | 归还功能 | 归还图书确认弹窗 | return_book.png |
| 9 | 借阅记录页 | 借阅记录列表页面 | borrow_records.png |
| 10 | 分类管理 | 分类侧边栏管理 | category_management.png |

## 注意事项

1. 确保 MySQL 服务已启动，端口为 3306
2. 数据库密码为 `1127`，如需修改请编辑 `backend/src/main/resources/application.yml`
3. 前端开发环境使用 Vite 代理转发，生产环境需配置正确的 API 地址