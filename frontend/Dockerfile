# ============================================================
# Stage 1: Build — Node 20 Alpine to build Vue 3 + Vite
# ============================================================
FROM node:20-alpine AS builder

WORKDIR /app

# Copy package files first to cache node_modules layer
COPY package.json package-lock.json* ./
RUN npm ci --silent

# Copy all source and build
COPY . .
ARG VITE_GOOGLE_CLIENT_ID=
ENV VITE_GOOGLE_CLIENT_ID=$VITE_GOOGLE_CLIENT_ID
RUN npm run build

# ============================================================
# Stage 2: Serve — Nginx Alpine small size (~25MB)
# ============================================================
FROM nginx:1.27-alpine AS runtime

# Remove default nginx config
RUN rm -rf /etc/nginx/conf.d/default.conf

# Copy nginx config custom
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copy build output from builder stage
COPY --from=builder /app/dist /usr/share/nginx/html

EXPOSE 80

HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
  CMD wget -qO- http://localhost:80 || exit 1

CMD ["nginx", "-g", "daemon off;"]
