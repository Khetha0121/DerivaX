
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],

  server: {
    proxy: {
      // Forward API requests to our Spring Boot backend.
      "/api": {
        target: "http://localhost:8090",
        changeOrigin: true,
      },
    },
  },
});
