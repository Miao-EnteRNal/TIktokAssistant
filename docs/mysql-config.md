# MySQL 配置完成

## 安装信息
- **安装路径**: `D:\mysql-8.0.46-winx64`
- **端口**: 3306
- **用户名**: root
- **密码**: root123
- **数据库**: drama_db

## 启动 MySQL

由于没有管理员权限安装服务，每次需要手动启动：

```cmd
D:\mysql-8.0.46-winx64\bin\mysqld.exe --standalone
```

或在后台运行：
```cmd
start /B D:\mysql-8.0.46-winx64\bin\mysqld.exe --standalone
```

## 连接 MySQL

```cmd
D:\mysql-8.0.46-winx64\bin\mysql.exe -u root -proot123
```

## 停止 MySQL

```cmd
D:\mysql-8.0.46-winx64\bin\mysqladmin.exe -u root -proot123 shutdown
```

## 配置环境变量（可选）

添加到系统 PATH：
```
D:\mysql-8.0.46-winx64\bin
```

## 项目配置

后端 `application.yml` 已配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/drama_db?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: root123
```

## 启动后端

```bash
cd D:\DY\backend
mvn spring-boot:run
```