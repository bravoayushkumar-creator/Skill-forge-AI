/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  darkMode: 'class', // Enables class-based dark mode
  theme: {
    extend: {
      colors: {
        // Original SkillForge AI color token definitions
        brand: {
          navy: '#0b132b',
          blue: '#1c2541',
          accent: '#3a506b',
          lightBlue: '#5bc0be',
          lightAccent: '#6fffe9'
        }
      }
    },
  },
  plugins: [],
}
