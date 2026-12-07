import { createTheme } from '@mui/material/styles';

const theme = createTheme({
  palette: {
    mode: 'light',
    primary: { main: '#12346B', dark: '#0B1D3A', light: '#315A99' },
    secondary: { main: '#F36B32' },
    success: { main: '#16845B' },
    warning: { main: '#D98B16' },
    error: { main: '#C43D4B' },
    background: { default: '#F4F6FA', paper: '#FFFFFF' },
    text: { primary: '#18263D', secondary: '#68768C' },
  },
  typography: {
    fontFamily: 'Inter, Roboto, Arial, sans-serif',
    h4: { fontWeight: 800, letterSpacing: '-0.035em' },
    h5: { fontWeight: 750, letterSpacing: '-0.025em' },
    h6: { fontWeight: 700 },
    button: { textTransform: 'none', fontWeight: 700 },
  },
  shape: { borderRadius: 12 },
  components: {
    MuiCard: { styleOverrides: { root: { border: '1px solid #E7ECF3', boxShadow: '0 5px 22px rgba(20,43,80,0.045)' } } },
    MuiButton: { styleOverrides: { root: { borderRadius: 9, textTransform: 'none' } } },
  },
});

export default theme;