# ecommerce-project

## 项目简介
ecommerce-project 是一个 Java 学习与实践的电商模拟系统，仅用于学习和练手。  
模拟电商平台基础功能：商品展示、购物车、订单管理等。**不适合生产环境**，也不提供真实支付或用户数据处理。

## 功能列表
- 用户注册与登录（Token 权限验证）
- 商品浏览与搜索
- 购物车管理
- 订单创建与管理
- 分页显示商品与订单
- 前后端分离架构（Java 8 后端 + Vue 前端）

## 技术栈
- Java 8 + Spring Boot
- Vue.js
- MySQL
- Token 权限管理
- Maven 构建

## 快速部署指南

```bash
# 克隆仓库
git clone https://github.com/blackboom-cmd/ecommerce-project.git
cd ecommerce-project

# 初始化数据库
# 打开 src/main/resources/application.yml 或 application.properties
# 将数据库名、用户名和密码改成你自己的

例如: username: root
      password: 123456

# src/main/resources/application.yml 或 application.properties
jwt:
  secret: YOUR_SECRET_KEY  # 建议修改成自己的随机字符串
  expiration: 86400000     # Token 有效期，单位毫秒，可根据需要调整

# 启动前端
cd frontend
npm install
npm run dev

# 启动后端（新开终端窗口）
