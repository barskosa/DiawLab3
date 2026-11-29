import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// Em desenvolvimento o Vite repassa /api para o Spring Boot (mesma origem, sem CORS).
const target = process.env.API_PROXY_TARGET || "http://127.0.0.1:8080";
const proxy = { "/api": { target, changeOrigin: true } };

export default defineConfig({
  plugins: [react()],
  server: { port: 5173, proxy },
  preview: { port: 4173, proxy },
});
