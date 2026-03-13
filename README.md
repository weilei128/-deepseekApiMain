# 简易商城系统

基于 Spring Boot + H5 开发的简易商城系统，使用 CSV 文件存储数据。

## 功能特性

- 用户登录（用户名 + 密码）
- 商品浏览和购买
- 订单查询
- 管理员商品管理（增删改查）
- 管理员订单查询
- 使用 CSV 文件存储数据，无需数据库

## 技术栈

- Java 8
- Spring Boot 2.7.18
- Thymeleaf
- Apache Commons CSV
- HTML5 + CSS3

## 项目结构

```
simple-shop/
├── src/
│   └── main/
│       ├── java/com/example/shop/
│       │   ├── ShopApplication.java          # 启动类
│       │   ├── controller/
│       │   │   └── ShopController.java       # 控制器
│       │   ├── service/
│       │   │   └── ShopService.java          # 服务层
│       │   ├── model/
│       │   │   ├── User.java                 # 用户实体
│       │   │   ├── Product.java              # 商品实体
│       │   │   └── Order.java                # 订单实体
│       │   └── util/
│       │       └── CsvUtil.java              # CSV工具类
│       └── resources/
│           ├── application.properties         # 配置文件
│           └── templates/
│               ├── login.html                 # 登录页面
│               ├── user.html                  # 用户页面
│               └── admin.html                 # 管理后台
├── data/                                      # CSV数据文件目录（自动创建）
└── pom.xml
```

## 快速开始

### 环境要求

- JDK 8 或更高版本
- Maven 3.6 或更高版本

### 运行项目

1. 克隆或下载项目到本地

2. 使用 Maven 编译并运行：

```bash
mvn spring-boot:run
```

或者先打包再运行：

```bash
mvn clean package
java -jar target/simple-shop-1.0-SNAPSHOT.jar
```

3. 访问系统：

打开浏览器，访问 `http://localhost:8080`

## 测试账号

### 管理员账号
- 用户名：`admin`
- 密码：`admin123`

### 普通用户账号
- 用户名：`user1`
- 密码：`user123`
- 用户名：`user2`
- 密码：`user123`

## 数据存储

系统使用 CSV 文件存储数据，文件位置：

- `data/users.csv` - 用户数据
- `data/products.csv` - 商品数据
- `data/orders.csv` - 订单数据

首次启动时，系统会自动创建这些文件并初始化示例数据。

## 使用说明

### 普通用户
1. 使用普通用户账号登录
2. 浏览商品列表
3. 输入购买数量，点击"购买"按钮
4. 查看"我的订单"列表

### 管理员
1. 使用管理员账号登录
2. 查看所有商品及其库存
3. 添加、编辑、删除商品
4. 查看所有订单记录

## 配置说明

在 `application.properties` 中可以修改：

- `server.port` - 服务器端口（默认 8080）
- `csv.data.path` - CSV 文件存储路径（默认 data/）
