FROM node:26-alpine AS build
WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY . .
ARG VITE_WS_URL=/ws
ARG VITE_KRCG_DATA_URL=https://static.krcg.org/data/vtes.json
ARG VITE_BUILD_NUMBER=""
ENV VITE_WS_URL=${VITE_WS_URL}
ENV VITE_KRCG_DATA_URL=${VITE_KRCG_DATA_URL}
ENV VITE_BUILD_NUMBER=${VITE_BUILD_NUMBER}

RUN npm run build

FROM nginx:1.31-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80
