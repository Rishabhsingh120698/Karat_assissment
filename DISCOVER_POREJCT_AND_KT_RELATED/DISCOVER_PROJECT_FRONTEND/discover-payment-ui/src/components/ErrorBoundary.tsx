import React from 'react';
import { Alert, Box, Button, Paper, Stack, Typography } from '@mui/material';

type Props = { children: React.ReactNode };
type State = { hasError: boolean; message: string };

export default class ErrorBoundary extends React.Component<Props, State> {
  state: State = { hasError: false, message: '' };
  static getDerivedStateFromError(error: unknown): State {
    return { hasError: true, message: error instanceof Error ? error.message : 'An unexpected interface error occurred.' };
  }
  componentDidCatch(error: Error, info: React.ErrorInfo) {
    console.error('Discover Pay workspace render error:', error, info.componentStack);
  }
  render() {
    if (this.state.hasError) {
      return <Box sx={{minHeight:'55vh',display:'grid',placeItems:'center',p:3}}><Paper sx={{maxWidth:620,p:3,borderRadius:4}}><Stack spacing={2}><Typography variant="h5" fontWeight={900}>This workspace could not be displayed</Typography><Alert severity="error">{this.state.message}</Alert><Typography color="text.secondary" fontSize={13}>The rest of Discover Pay is protected. Return to Overview and reopen this workspace. If the problem repeats, check the browser console and backend response.</Typography><Button variant="contained" onClick={()=>this.setState({hasError:false,message:''})}>Try again</Button></Stack></Paper></Box>;
    }
    return this.props.children;
  }
}
