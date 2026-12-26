# Step 1: build the Angular app
FROM node:24-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
# The pipeline publishes the backend on port 8081 (8080 is used by Oracle)
RUN sed -i 's#localhost:8080#localhost:8081#g' src/app/services/*.ts
RUN npm run build

# Step 2: serve it with nginx
FROM nginx:alpine
# Send every Angular route to index.html
RUN printf 'server {\n  listen 80;\n  root /usr/share/nginx/html;\n  location / {\n    try_files $uri $uri/ /index.html;\n  }\n}\n' > /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
