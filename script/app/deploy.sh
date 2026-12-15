#!/usr/bin/env bash
# Itxinfei 容器编排辅助脚本
# 用法：sh script/app/deploy.sh [infra|base|core|pull|stop|stopCore|rm|rmiNoneTag]
# 说明：在任意目录执行都可以，脚本会自动切到自身所在目录。

set -u

cd "$(dirname "$0")" || exit 1

#使用说明，用来提示输入参数
usage(){
  cat <<'EOF'
Usage: sh script/app/deploy.sh [infra|base|core|pull|stop|stopCore|rm|rmiNoneTag]

  infra       仅启动中间件：MySQL 8.4 + Redis 8 + Nacos 3.x（推荐先执行）
  base        启动可选基础设施：nginx / sentinel / seata / skywalking
  core        启动应用服务（gateway / auth / user / system / resource / log / doc / admin）
  pull        拉取应用服务镜像
  stop        停止全部容器
  stopCore    只停止应用服务
  rm          删除全部容器（保留数据卷）
  rmiNoneTag  清理 tag 为 none 的悬空镜像

启动顺序：infra -> base（可选）-> core；应用内部按 system -> user -> resource -> auth -> log -> doc -> admin -> gateway。
EOF
  exit "${1:-1}"
}

case "${1:-}" in
  "" ) usage 1 ;;
  -h|--help|help) usage 0 ;;
  infra|base|core|pull|stop|stopCore|rm|rmiNoneTag) ;;
  *) usage 1 ;;
esac

# 兼容 Docker Compose v2（docker compose）与 v1（docker-compose）
if docker compose version >/dev/null 2>&1; then
  COMPOSE="docker compose"
elif command -v docker-compose >/dev/null 2>&1; then
  COMPOSE="docker-compose"
else
  echo "未找到 Docker Compose，请先安装 Docker Engine 与 Compose 插件：https://docs.docker.com/compose/install/"
  exit 1
fi

#启动中间件（依赖健康检查，全部 healthy 后再启应用）
infra(){
  $COMPOSE up -d mysql redis nacos
  echo "等待中间件就绪：$COMPOSE ps"
}

#启动基础支撑模块
base(){
  $COMPOSE up -d nginx nacos sentinel seata skywalking-oap skywalking-ui
}

#启动核心程序模块
core(){
  $COMPOSE up -d itxinfei-gateway itxinfei-auth itxinfei-user itxinfei-system itxinfei-resource itxinfei-log itxinfei-doc itxinfei-admin
}

#关闭核心程序模块
stopCore(){
  $COMPOSE stop itxinfei-gateway itxinfei-auth itxinfei-user itxinfei-system itxinfei-resource itxinfei-log itxinfei-doc itxinfei-admin
}

#下载核心程序模块镜像
pull(){
  $COMPOSE pull itxinfei-gateway itxinfei-auth itxinfei-user itxinfei-system itxinfei-resource itxinfei-log itxinfei-doc itxinfei-admin
}

#关闭所有模块
stop(){
  $COMPOSE stop
}

#删除所有模块
rm(){
  $COMPOSE rm
}

#删除Tag为空的镜像
rmiNoneTag(){
  docker images | grep none | awk '{print $3}' | xargs -r docker rmi -f
}

#根据输入参数，选择执行对应方法，不输入则执行使用说明
case "${1:-}" in
"infra")
  infra
;;
"base")
  base
;;
"core")
  core
;;
"stop")
  stop
;;
"rm")
  rm
;;
"rmiNoneTag")
  rmiNoneTag
;;
"stopCore")
  stopCore
;;
"pull")
  pull
;;
*)
  usage
;;
esac
