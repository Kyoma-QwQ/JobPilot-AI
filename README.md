# JobPilot AI 求职智能体

JobPilot 是一个面向求职准备的前后端项目，包含岗位推荐、岗位详情、面试题评分、收藏、错题集、个人题库、历史记录、Spring AI Tool Calling 和连续追问等功能。

## 项目结构

```text
job-agent-lab/  Spring Boot 后端
job-agent-web/  Vue 3 前端
```

## 技术栈

- Java 17、Spring Boot 4.0.7、Spring AI 2.0.0
- Spring Data JPA、MySQL、JWT、BCrypt
- Vue 3.4.38、Vue Router 4、Vite 4.5.14
- DeepSeek Chat Model

## 本地准备

后端不会在代码中保存数据库密码、邮箱授权码、JWT 密钥或 DeepSeek API Key。启动前需要设置以下环境变量：

```text
DB_URL               可选，默认连接本机 job_agent 数据库
DB_USERNAME          可选，默认 root
DB_PASSWORD          必填
MAIL_USERNAME        必填，QQ 邮箱地址
MAIL_AUTH_CODE       必填，QQ 邮箱 SMTP 授权码
JWT_SECRET           必填，至少 32 字节的安全随机密钥
DEEPSEEK_API_KEY     必填
```

先创建数据库：

```powershell
mysql -u root -p < job-agent-lab/database/create_database.sql
```

Windows 用户可以运行后端目录中的安全配置脚本。脚本通过隐藏输入保存用户级环境变量，不会把秘密写入项目：

```powershell
cd job-agent-lab
.\configure-local-env.ps1
```

## 启动后端

```powershell
cd job-agent-lab
$env:JAVA_HOME = "你的JDK17目录"
.\mvnw.cmd spring-boot:run
```

后端默认运行在 `http://localhost:8082`。

## 启动前端

项目兼容 Node.js 14.21.3：

```powershell
cd job-agent-web
npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`，开发代理会将 `/backend` 请求转发到本地后端。

## 构建

```powershell
cd job-agent-lab
.\mvnw.cmd -DskipTests package

cd ..\job-agent-web
npm run build
```

## 安全说明

- 不要提交 `.env`、本地配置覆盖文件、数据库导出、日志、证书或密钥文件。
- 不要把任何真实密码、邮箱授权码、JWT 密钥或 API Key 写入源码。
- 公开仓库前请再次检查 Git 暂存区中是否包含本地配置和构建产物。
