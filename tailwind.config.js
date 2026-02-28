/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./**/*.{wxml,js,wxss,json}"
  ],
  theme: {
    extend: {
      colors: {
        bg: "#050816",
        card: "#020617",
        primary: "#22c55e"
      }
    }
  },
  corePlugins: {
    preflight: false
  },
  plugins: []
};

