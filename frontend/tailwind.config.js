/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary: {
          50: '#e6f0ed',
          100: '#cce1dc',
          200: '#99c3b9',
          300: '#66a596',
          400: '#338773',
          500: '#1a4d3e',
          600: '#154032',
          700: '#103026',
          800: '#0a201a',
          900: '#05100d',
        },
        secondary: {
          50: '#f5f5f5',
          100: '#ebebeb',
          200: '#d6d6d6',
          300: '#c2c2c2',
          400: '#adadad',
          500: '#999999',
          600: '#7a7a7a',
          700: '#5c5c5c',
          800: '#3d3d3d',
          900: '#1f1f1f',
        }
      },
    },
  },
  plugins: [],
}
