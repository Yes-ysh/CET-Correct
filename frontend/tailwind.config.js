/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary: '#2563EB',
        'primary-light': '#EFF6FF',
        'primary-dark': '#1D4ED8',
        warning: '#FF9A3C',
        success: '#34D399',
        danger: '#F87171',
      },
      fontFamily: {
        sans: ['Inter', 'PingFang SC', 'Microsoft YaHei', 'sans-serif'],
      },
      boxShadow: {
        'soft': '0 4px 20px rgba(37, 99, 235, 0.06)',
        'soft-hover': '0 8px 30px rgba(37, 99, 235, 0.12)',
        'dropdown': '0 4px 24px rgba(0, 0, 0, 0.08)',
      },
      borderRadius: {
        'card': '20px',
        'btn': '16px',
      }
    },
  },
  plugins: [],
}
