/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ['./src/main/resources/templates/**/*.html'],
  theme: {
    extend: {
      fontFamily: {
        sans: ['DM Sans', 'system-ui', '-apple-system', 'sans-serif'],
        serif: ['Playfair Display', 'Georgia', 'serif'],
      },
      colors: {
        brand: {
          orange: '#e89830',
          'orange-dark': '#d07a1e',
          'orange-light': '#f0b060',
          'orange-glow': '#f5d9a8',
        },
        surface: {
          cream: '#faf6ef',
          card: '#ffffff',
          'card-hover': '#f5f0e5',
          input: '#f8f4ec',
          border: 'rgba(180,165,140,0.15)',
          'border-light': 'rgba(180,165,140,0.25)',
        },
        text: {
          primary: '#2a2218',
          secondary: '#5a5040',
          muted: '#8a7e6e',
          light: '#b0a590',
        },
      },
    },
  },
  plugins: [],
};
