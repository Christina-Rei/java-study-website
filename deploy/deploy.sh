#!/usr/bin/env bash
# java智学 一键部署脚本（传统部署：JDK17 + Maven + Node18 + Nginx + MySQL8）
#
# 在服务器上、仓库根目录执行（需 root 权限）：
#   sudo bash deploy/deploy.sh
#
# 可用环境变量覆盖：
#   DB_USERNAME  MySQL 账号（默认 zhixue）
#   DB_PASSWORD  MySQL 密码（未设置时脚本会交互询问）
#   JWT_SECRET   JWT 签名密钥（未设置时自动随机生成）
set -euo pipefail

APP_DIR=/opt/java-zhixue
SERVICE_NAME=java-zhixue-backend
DB_USERNAME="${DB_USERNAME:-zhixue}"

log() { printf '\n\033[1;36m==> %s\033[0m\n' "$*"; }

# 0) 依赖自检
for cmd in java mvn node npm nginx mysql; do
  if ! command -v "$cmd" >/dev/null 2>&1; then
    echo "缺少依赖：$cmd，请先安装（见根目录 README「云服务器部署」- 环境准备）"
    exit 1
  fi
done

# 1) 数据库密码与 JWT 密钥
if [[ -z "${DB_PASSWORD:-}" ]]; then
  read -rsp "请输入 MySQL 账号 ${DB_USERNAME} 的密码（不会回显）：" DB_PASSWORD; echo
fi
if [[ -z "${JWT_SECRET:-}" ]]; then
  JWT_SECRET="$(openssl rand -hex 32)"
fi

# 2) 构建后端 jar
log "构建后端 jar"
(cd backend && mvn -q clean package -DskipTests)
mkdir -p "$APP_DIR/backend/logs"
cp backend/target/java-zhixue-*.jar "$APP_DIR/backend/java-zhixue.jar"

# 3) 构建前端
log "构建前端"
(cd frontend && (npm ci || npm install) && npm run build)
rm -rf "$APP_DIR/frontend"
mkdir -p "$APP_DIR/frontend"
cp -r frontend/dist/. "$APP_DIR/frontend/"

# 4) 写入后端环境变量
log "写入后端环境变量"
cat > "$APP_DIR/backend/env" <<EOF
DB_USERNAME=${DB_USERNAME}
DB_PASSWORD=${DB_PASSWORD}
JWT_SECRET=${JWT_SECRET}
EOF
chmod 600 "$APP_DIR/backend/env"

# 5) 安装 Nginx 配置
log "安装 Nginx 配置"
cp deploy/nginx.conf /etc/nginx/conf.d/java-zhixue.conf
nginx -t
systemctl reload nginx || service nginx reload

# 6) 安装并启动后端服务
log "安装并启动后端服务"
cp deploy/java-zhixue-backend.service /etc/systemd/system/${SERVICE_NAME}.service
systemctl daemon-reload
systemctl enable "$SERVICE_NAME"    # 确保开机自启
systemctl restart "$SERVICE_NAME"   # 重启加载新 jar（enable --now 不会重启已运行的服务）

log "部署完成"
echo "前端：   http://<服务器IP或域名>/"
echo "后端：   http://127.0.0.1:8080/api/..."
echo "后端日志：tail -f $APP_DIR/backend/logs/app.log"
echo "服务状态：systemctl status $SERVICE_NAME"
