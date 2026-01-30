export default {
    content: [
      "./index.html",
      "./src/**/*.{ts,tsx}",   // важно: ts/tsx
    ],
    theme: { extend: {} },
    plugins: [],
  } satisfies import("tailwindcss").Config;
  