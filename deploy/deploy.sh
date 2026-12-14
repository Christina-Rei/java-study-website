#!/usr/bin/env bash
# 在服务器源码根目录执行 sudo bash deploy/deploy.sh
set -euo pipefail
cd "$(dirname "$0")/.."
APP_DIR=/opt/java-zhixue
SERVICE_NAME=java-zhixue-backend
SITE=/etc/nginx/conf.d/java-zhixue.conf
MODE=${1:-deploy}
[[ $EUID == 0 ]] || { echo '请使用 sudo 执行'; exit 1; }
[[ $# -le 1 && "$MODE" =~ ^(deploy|--rotate-key|--disable-ai)$ ]] || { echo '可选参数 --rotate-key 或 --disable-ai'; exit 1; }
for cmd in java mvn node npm nginx python3 systemctl curl useradd flock; do
  command -v "$cmd" >/dev/null || { echo "缺少依赖 $cmd"; exit 1; }
done
exec 9>/run/java-zhixue-deploy.lock
flock -n 9 || { echo '已有部署在运行'; exit 1; }
umask 022
install -d -m 755 "$APP_DIR" "$APP_DIR/backend" "$APP_DIR/backend/logs" "$APP_DIR/frontend"
if ! id java-zhixue >/dev/null 2>&1; then
  useradd --system --no-create-home --shell /usr/sbin/nologin java-zhixue
fi
echo '构建后端和前端'
(
  unset DEEPSEEK_API_KEY DB_PASSWORD JWT_SECRET SPRING_DATASOURCE_PASSWORD SPRING_DATASOURCE_URL
  (cd backend && mvn -q clean package -DskipTests)
  (cd frontend && npm ci --no-audit --no-fund && npm run build)
)
echo '检查环境配置，已有设置优先'
python3 deploy/configure_env.py "$MODE"
unset DEEPSEEK_API_KEY DB_PASSWORD JWT_SECRET
chown root:root "$APP_DIR/backend/env"
if [[ ! -e "$SITE" ]]; then
  install -m 644 deploy/nginx.conf "$SITE"
else
  echo "保留现有 Nginx 配置 $SITE"
fi
nginx -t
install -m 644 backend/target/java-zhixue-1.0.0.jar "$APP_DIR/backend/java-zhixue.jar.new"
mv -f "$APP_DIR/backend/java-zhixue.jar.new" "$APP_DIR/backend/java-zhixue.jar"
install -m 644 deploy/java-zhixue-backend.service "/etc/systemd/system/$SERVICE_NAME.service"
systemctl daemon-reload
systemctl enable "$SERVICE_NAME"
systemctl restart "$SERVICE_NAME"
for i in {1..60}; do
  if curl -fs --max-time 3 http://127.0.0.1:8080/api/home | grep -Eq '"code"[[:space:]]*:[[:space:]]*0[,}]'; then
    cp -r frontend/dist/. "$APP_DIR/frontend/"
    systemctl reload-or-restart nginx
    echo '部署完成。前端端口由 Nginx 配置决定，默认 80。'
    echo "日志 $APP_DIR/backend/logs/app.log"
    exit 0
  fi
  sleep 2
done
echo "后端健康检查失败，请检查 $APP_DIR/backend/logs/app.log 及数据库配置" >&2
exit 1
