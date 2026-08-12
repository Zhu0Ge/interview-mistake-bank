# ===== Stage 1 构建前端静态文件 =====
FROM node:20-alpine AS builder
WORKDIR /app
# 先拷依赖清单，利用层缓存
COPY package.json package-lock.json ./
RUN npm install
# 再拷源码构建
COPY . .
RUN npm run build

# ===== Stage 2 运行：nginx 托管 =====
FROM nginx:1.27-alpine
# 把构建产物拷到 nginx 默认站点目录
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80