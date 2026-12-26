import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig(({ command, mode }) => ({
  plugins: [
    react(),
    {
      name: "require-api-url-for-production-build",
      configResolved(config) {
        if (command === "build" && mode === "production" && !config.env.VITE_API_URL?.trim()) {
          throw new Error("Defina VITE_API_URL antes de gerar o build de produção.");
        }
      },
    },
  ],
  server: { host: "0.0.0.0", port: 5173 },
}));
