# MySQL 8.0 安装指南

## 下载 MySQL

**官方下载链接：**
https://dev.mysql.com/downloads/mysql/

选择：
- Operating System: Windows
- Architecture: x86_64 (64-bit)
- 版本: MySQL Community Server 8.0.40
- 下载类型: **Windows ZIP Archive** (免安装版，推荐) 或 **Windows Installer** (安装版)

**国内镜像下载：**
如果官方下载慢，可以使用以下镜像：
- 阿里云: https://mirrors.aliyun.com/mysql/
- 清华大学: https://mirrors.tuna.tsinghua.edu.cn/mysql/

## 安装方式 A: ZIP 免安装版（推荐）

### 1. 解压
将下载的 `mysql-8.0.40-winx64.zip` 解压到：`D:\mysql-8.0`

### 2. 创建配置文件
在 `D:\mysql-8.0` 目录下创建 `my.ini` 文件：

```ini
[mysqld]
# 设置端口
port=3306

# 设置安装目录
basedir=D:/mysql-8.0

# 设置数据目录
datadir=D:/mysql-8.0/data

# 最大连接数
max_connections=200

# 字符集
character-set-server=utf8mb4
collation-server=utf8mb4_unicode_ci

# 存储引擎
default-storage-engine=INNODB

[client]
default-character-set=utf8mb4
```

### 3. 初始化数据库
打开命令提示符（管理员权限），执行：

```cmd
cd D:\mysql-8.0\bin
mysqld --initialize --console
```

**注意：** 执行后会输出临时密码，类似：
```
[Note] A temporary password is generated for root@localhost: Abc123!xyz
```
**请记录这个临时密码！**

### 4. 安装服务
```cmd
cd D:\mysql-8.0\bin
mysqld --install MySQL
```

### 5. 启动服务
```cmd
net start MySQL
```

### 6. 修改密码
使用临时密码登录后修改：

```cmd
cd D:\mysql-8.0\bin
mysql -u root -p
```

输入临时密码后执行：

```sql
ALTER USER 'root'@'localhost' IDENTIFIED BY 'root123';
FLUSH PRIVILEGES;
```

### 7. 创建项目数据库
```sql
CREATE DATABASE drama_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
SHOW DATABASES;
```

---

## 安装方式 B: MSI 安装版

### 1. 运行安装程序
双击下载的 MSI 安装文件

### 2. 选择安装类型
选择 **"Server only"** 或 **"Developer Default"**

### 3. 配置
- Type: **Development Computer**
- Port: **3306**
- Root Password: **root123** (与项目配置一致)

### 4. 完成安装
按照向导完成安装，MySQL服务会自动启动

### 5. 创建数据库
打开 MySQL Command Line Client：
```sql
CREATE DATABASE drama_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

---

## 验证安装

### 检查服务状态
```cmd
sc query MySQL
```

### 测试连接
```cmd
mysql -u root -proot123 -e "SHOW DATABASES;"
```

应该看到：
```
+--------------------+
| Database           |
+--------------------+
| drama_db           |
| information_schema |
| mysql              |
| performance_schema |
| sys                |
+--------------------+
```

---

## 常见问题

### Q: mysqld --initialize 报错
A: 确保 `my.ini` 配置正确，路径使用 `/` 而不是 `\`

### Q: 服务启动失败
A: 检查端口3306是否被占用：
```cmd
netstat -ano | findstr 3306
```

### Q: 无法用临时密码登录
A: 使用 `--skip-grant-tables` 模式重置密码：
```cmd
mysqld --console --skip-grant-tables --shared-memory
```
然后无密码登录修改密码。

---

## 配置环境变量（可选）

添加到系统 PATH：
```
D:\mysql-8.0\bin
```

这样可以直接使用 `mysql` 命令，无需进入 bin 目录。

---

## 安装完成后

返回项目目录，启动后端服务：
```cmd
cd D:\DY\backend
mvn spring-boot:run
```

后端会自动连接到 MySQL 并创建表结构。