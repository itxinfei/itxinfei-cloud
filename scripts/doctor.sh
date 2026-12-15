#!/usr/bin/env bash
# Itxinfei 启动自检脚本
#
# 检查项：JDK 25 / Maven 3.9.x / Node >= 24.16 / pnpm 11.x、
#         关键端口占用、MySQL / Redis / Nacos 连通性。
# 只做检查与提示，不修改任何配置、不安装任何软件。
#
# 用法：
#   bash scripts/doctor.sh
#   MYSQL_HOST=127.0.0.1 MYSQL_PASSWORD=*** bash scripts/doctor.sh
#
# 可用环境变量覆盖默认值：
#   MYSQL_HOST MYSQL_PORT MYSQL_USER MYSQL_PASSWORD MYSQL_DATABASE
#   REDIS_HOST REDIS_PORT REDIS_PASSWORD
#   NACOS_ADDR（默认 127.0.0.1:8848）

set -uo pipefail

MYSQL_HOST="${MYSQL_HOST:-127.0.0.1}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_USER="${MYSQL_USER:-xf}"
MYSQL_PASSWORD="${MYSQL_PASSWORD:-change-me}"
MYSQL_DATABASE="${MYSQL_DATABASE:-itxinfei}"

REDIS_HOST="${REDIS_HOST:-127.0.0.1}"
REDIS_PORT="${REDIS_PORT:-6379}"
REDIS_PASSWORD="${REDIS_PASSWORD:-change-me}"

NACOS_ADDR="${NACOS_ADDR:-127.0.0.1:8848}"
NACOS_ADDR="${NACOS_ADDR#http://}"
NACOS_ADDR="${NACOS_ADDR#https://}"
NACOS_ADDR="${NACOS_ADDR%/}"

FAIL=0
WARN=0

if [ -t 1 ]; then
  C_RESET=$'\033[0m'; C_RED=$'\033[31m'; C_GREEN=$'\033[32m'
  C_YELLOW=$'\033[33m'; C_BLUE=$'\033[36m'; C_DIM=$'\033[2m'
else
  C_RESET=''; C_RED=''; C_GREEN=''; C_YELLOW=''; C_BLUE=''; C_DIM=''
fi

section() { printf '\n%s== %s ==%s\n' "$C_BLUE" "$1" "$C_RESET"; }
ok()      { printf '  %s[通过]%s %s\n' "$C_GREEN" "$C_RESET" "$1"; }
warn()    { printf '  %s[注意]%s %s\n' "$C_YELLOW" "$C_RESET" "$1"; WARN=$((WARN + 1)); }
fail()    { printf '  %s[失败]%s %s\n' "$C_RED" "$C_RESET" "$1"; FAIL=$((FAIL + 1)); }
hint()    { printf '         %s修复：%s%s\n' "$C_DIM" "$1" "$C_RESET"; }

# 版本比较：$1 >= $2 返回 0
version_ge() {
  [ "$(printf '%s\n%s\n' "$2" "$1" | sort -V | head -n 1)" = "$2" ]
}

tcp_check() {
  local host="$1" port="$2"
  if command -v timeout >/dev/null 2>&1; then
    timeout 3 bash -c "exec 3<>/dev/tcp/${host}/${port}" >/dev/null 2>&1
  else
    bash -c "exec 3<>/dev/tcp/${host}/${port}" >/dev/null 2>&1
  fi
}

port_in_use() {
  local port="$1"
  if command -v ss >/dev/null 2>&1; then
    ss -ltn 2>/dev/null | awk -v p=":${port}$" '$4 ~ p {found=1} END {exit !found}'
  elif command -v lsof >/dev/null 2>&1; then
    lsof -nP -iTCP:"${port}" -sTCP:LISTEN >/dev/null 2>&1
  elif command -v netstat >/dev/null 2>&1; then
    netstat -ltn 2>/dev/null | awk -v p=":${port}$" '$4 ~ p {found=1} END {exit !found}'
  else
    tcp_check 127.0.0.1 "$port"
  fi
}

port_owner() {
  local port="$1"
  if command -v ss >/dev/null 2>&1; then
    ss -ltnp 2>/dev/null | awk -v p=":${port}$" '$4 ~ p {print $6; exit}'
  elif command -v lsof >/dev/null 2>&1; then
    lsof -nP -iTCP:"${port}" -sTCP:LISTEN 2>/dev/null | awk 'NR==2 {print $1 "/" $2}'
  fi
}

check_port() {
  local label="$1" port="$2" expect="$3" service="${4:-}"
  if port_in_use "$port"; then
    local owner
    owner="$(port_owner "$port")"
    if [ "$expect" = "idle" ]; then
      warn "${label} 端口 ${port} 已被占用${owner:+（$owner）}，可能与待启动服务冲突"
      hint "确认占用进程：ss -ltnp | grep ':${port}'；必要时停掉或改用其他端口"
    else
      ok "${label} 端口 ${port} 已监听${owner:+（$owner）}"
    fi
  else
    if [ "$expect" = "listen" ]; then
      warn "${label} 端口 ${port} 未监听，对应服务可能还没启动"
      hint "docker compose -f script/app/docker-compose.yml up -d ${service:-<服务名>}"
    else
      ok "${label} 端口 ${port} 空闲（未运行属正常）"
    fi
  fi
}

usage() {
  sed -n '2,15p' "$0" | sed 's/^# \{0,1\}//'
  exit 0
}

case "${1:-}" in
  -h|--help) usage ;;
esac

printf '%s\n' "Itxinfei 启动自检"
printf '%s\n' "时间：$(date '+%Y-%m-%d %H:%M:%S %Z')  主机：$(hostname 2>/dev/null || echo unknown)"

# ------------------------------------------------------------------
section "工具链"

if command -v java >/dev/null 2>&1; then
  JAVA_RAW="$(java -version 2>&1 | awk -F'"' '/version/ {print $2; exit}')"
  JAVA_MAJOR="${JAVA_RAW%%.*}"
  if [ -n "$JAVA_RAW" ] && version_ge "$JAVA_MAJOR" "25"; then
    ok "JDK ${JAVA_RAW}（要求 >= 25）"
  else
    fail "JDK ${JAVA_RAW:-未知}，要求 >= 25"
    hint "安装 JDK 25：sdk install java 25-tem（SDKMAN）或发行版 openjdk-25-jdk，然后重开终端"
  fi
else
  fail "未找到 java，要求 JDK 25"
  hint "安装 JDK 25 并把 \$JAVA_HOME/bin 加入 PATH；验证：java -version"
fi

if command -v mvn >/dev/null 2>&1; then
  MVN_VERSION="$(mvn -v 2>/dev/null | awk 'NR==1 {print $3}')"
  case "$MVN_VERSION" in
    3.9.*) ok "Maven ${MVN_VERSION}（要求 3.9.x）" ;;
    *) fail "Maven ${MVN_VERSION:-未知}，要求 3.9.x"
       hint "安装 Maven 3.9.x 并调整 PATH 优先级；验证：mvn -v" ;;
  esac
else
  fail "未找到 mvn，要求 Maven 3.9.x"
  hint "安装 Maven 3.9.x（sdk install maven 3.9.11 或解压官方二进制包）"
fi

if command -v node >/dev/null 2>&1; then
  NODE_VERSION="$(node -v 2>/dev/null | sed 's/^v//')"
  if version_ge "$NODE_VERSION" "24.16.0"; then
    ok "Node ${NODE_VERSION}（要求 >= 24.16.0）"
  else
    fail "Node ${NODE_VERSION:-未知}，要求 >= 24.16.0（见仓库 .nvmrc）"
    hint "nvm install 24.16.0 && nvm use 24.16.0"
  fi
else
  fail "未找到 node，要求 >= 24.16.0"
  hint "安装 nvm 后执行 nvm install 24.16.0（仓库根目录有 .nvmrc）"
fi

if command -v pnpm >/dev/null 2>&1; then
  PNPM_VERSION="$(pnpm -v 2>/dev/null)"
  if version_ge "$PNPM_VERSION" "11.0.0"; then
    ok "pnpm ${PNPM_VERSION}（要求 11.x）"
  else
    fail "pnpm ${PNPM_VERSION:-未知}，要求 11.x"
    hint "corepack enable && corepack prepare pnpm@11.16.0 --activate"
  fi
else
  fail "未找到 pnpm，要求 11.x"
  hint "corepack enable && corepack prepare pnpm@11.16.0 --activate"
fi

if command -v docker >/dev/null 2>&1; then
  if docker compose version >/dev/null 2>&1 || command -v docker-compose >/dev/null 2>&1; then
    ok "Docker Compose 可用"
  else
    warn "找到 docker 但没有 Compose 插件"
    hint "安装 docker-compose-plugin，或改用 script/app/deploy.sh 的提示"
  fi
else
  warn "未找到 docker；一键编排需要 Docker"
  hint "安装 Docker Engine + Compose 插件：https://docs.docker.com/compose/install/"
fi

# ------------------------------------------------------------------
section "端口"

check_port "MySQL" 3306 listen mysql
check_port "Redis" 6379 listen redis
check_port "Nacos" 8848 listen nacos
check_port "Nacos 控制台" 8080 listen nacos
check_port "网关" 9000 idle
check_port "授权服务" 9001 idle
check_port "系统服务" 9002 idle
check_port "用户服务" 9003 idle
check_port "资源服务" 9004 idle
check_port "服务监控" 8868 idle
check_port "聚合文档" 18000 idle
check_port "日志服务" 17000 idle
check_port "单体启动" 9999 idle

# ------------------------------------------------------------------
section "中间件连通性"

# MySQL
if ! tcp_check "$MYSQL_HOST" "$MYSQL_PORT"; then
  fail "MySQL ${MYSQL_HOST}:${MYSQL_PORT} 不可达"
  hint "docker compose -f script/app/docker-compose.yml up -d mysql；首次启动会自动执行 sql/mysql_create_core.sql"
elif command -v mysql >/dev/null 2>&1; then
  if MYSQL_PWD="$MYSQL_PASSWORD" mysql --connect-timeout=3 -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" -N -B \
      -e "SELECT 1" >/dev/null 2>&1; then
    ok "MySQL ${MYSQL_HOST}:${MYSQL_PORT} 可连接（账号 ${MYSQL_USER}）"
    SCHEMA_COUNT="$(MYSQL_PWD="$MYSQL_PASSWORD" mysql --connect-timeout=3 -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" -N -B \
      -e "SELECT COUNT(*) FROM information_schema.SCHEMATA WHERE SCHEMA_NAME='${MYSQL_DATABASE}'" 2>/dev/null)"
    if [ "${SCHEMA_COUNT:-0}" = "1" ]; then
      ok "数据库 ${MYSQL_DATABASE} 已存在"
    else
      fail "数据库 ${MYSQL_DATABASE} 不存在"
      hint "mysql -h${MYSQL_HOST} -P${MYSQL_PORT} -u${MYSQL_USER} -p < sql/mysql_create_core.sql"
    fi
  else
    fail "MySQL ${MYSQL_HOST}:${MYSQL_PORT} 端口通但连接失败（账号 ${MYSQL_USER}）"
    hint "核对 MYSQL_USER / MYSQL_PASSWORD；容器首次初始化需要几十秒，可看 docker compose logs -f mysql"
  fi
elif command -v mysqladmin >/dev/null 2>&1; then
  if MYSQL_PWD="$MYSQL_PASSWORD" mysqladmin --connect-timeout=3 -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" ping --silent >/dev/null 2>&1; then
    warn "MySQL 端口可达，但本机没有 mysql 客户端，无法校验账号与 ${MYSQL_DATABASE} 库"
    hint "安装 mysql 客户端（sudo apt-get install mysql-client）后可完整校验"
  else
    fail "MySQL ${MYSQL_HOST}:${MYSQL_PORT} 连接失败"
    hint "检查容器状态与端口映射：docker compose ps；必要时看 docker compose logs mysql"
  fi
else
  warn "MySQL 端口可达，但本机没有 mysql/mysqladmin，跳过账号与库校验"
  hint "安装 mysql 客户端后可完整校验；或直接看应用启动日志"
fi

# Redis
if ! tcp_check "$REDIS_HOST" "$REDIS_PORT"; then
  fail "Redis ${REDIS_HOST}:${REDIS_PORT} 不可达"
  hint "docker compose -f script/app/docker-compose.yml up -d redis"
elif command -v redis-cli >/dev/null 2>&1; then
  REDIS_PING="$(redis-cli --no-auth-warning -h "$REDIS_HOST" -p "$REDIS_PORT" -a "$REDIS_PASSWORD" -n 10 ping 2>/dev/null)"
  if [ "$REDIS_PING" = "PONG" ]; then
    ok "Redis ${REDIS_HOST}:${REDIS_PORT} 可连接，database 10 正常"
  else
    fail "Redis 端口通但连接/认证失败（database 10）"
    hint "核对 REDIS_PASSWORD；用 redis-cli -h ${REDIS_HOST} -p ${REDIS_PORT} -a '***' -n 10 ping 复现"
  fi
else
  warn "Redis 端口可达，但本机没有 redis-cli，跳过认证与 db 10 校验"
  hint "安装 redis-tools：sudo apt-get install redis-tools"
fi

# Nacos
if ! tcp_check "${NACOS_ADDR%%:*}" "${NACOS_ADDR##*:}"; then
  fail "Nacos ${NACOS_ADDR} 不可达"
  hint "docker compose -f script/app/docker-compose.yml up -d nacos；启动后导入 config-templates/nacos/ 模板"
elif command -v curl >/dev/null 2>&1; then
  NACOS_CODE="$(curl -s -o /dev/null -w '%{http_code}' --connect-timeout 3 --max-time 5 \
    "http://${NACOS_ADDR}/nacos/v3/admin/core/state/readiness" 2>/dev/null)"
  case "$NACOS_CODE" in
    2*) ok "Nacos ${NACOS_ADDR} 就绪（HTTP ${NACOS_CODE}）" ;;
    3*) ok "Nacos ${NACOS_ADDR} 可达（HTTP ${NACOS_CODE}，跟随重定向可看控制台）" ;;
    401|403) warn "Nacos ${NACOS_ADDR} 可达但需要鉴权（HTTP ${NACOS_CODE}）"
             hint "检查 NACOS_AUTH_TOKEN / NACOS_AUTH_IDENTITY_KEY/VALUE 与 compose 是否一致" ;;
    *) fail "Nacos ${NACOS_ADDR} 返回异常（HTTP ${NACOS_CODE:-000}）"
       hint "docker compose logs -f nacos；确认 8848 未被其他进程占用" ;;
  esac
else
  warn "Nacos 端口可达，但本机没有 curl，跳过就绪检查"
fi

# ------------------------------------------------------------------
section "结果"

if [ "$FAIL" -gt 0 ]; then
  printf '  %s%d 项失败，%d 项注意。%s\n' "$C_RED" "$FAIL" "$WARN" "$C_RESET"
  printf '  先按上面的「修复」逐条处理，再重跑：bash scripts/doctor.sh\n'
  exit 1
elif [ "$WARN" -gt 0 ]; then
  printf '  %s0 项失败，%d 项注意。工具链可用，注意项按需处理。%s\n' "$C_YELLOW" "$WARN" "$C_RESET"
else
  printf '  %s全部检查通过。%s\n' "$C_GREEN" "$C_RESET"
fi

exit 0
