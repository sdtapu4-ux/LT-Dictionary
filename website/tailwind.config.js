/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,ts,jsx,tsx}"],
  theme: {
    extend: {
      fontFamily: {
        display: ["Outfit", "Plus Jakarta Sans", "Noto Sans Bengali", "sans-serif"],
        sans: ["Plus Jakarta Sans", "Noto Sans Bengali", "system-ui", "sans-serif"],
        bengali: ["Noto Sans Bengali", "Plus Jakarta Sans", "sans-serif"],
        mono: ["JetBrains Mono", "monospace"]
      }
    }
  },
  plugins: []
};
