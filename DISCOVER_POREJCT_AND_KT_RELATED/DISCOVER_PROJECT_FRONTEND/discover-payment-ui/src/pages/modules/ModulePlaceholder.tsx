import { Card, CardContent, Chip, Stack, Typography, List, ListItem, ListItemIcon, ListItemText } from '@mui/material';
import CheckCircleOutlineRoundedIcon from '@mui/icons-material/CheckCircleOutlineRounded';

interface Props { title: string; description: string; capabilities: string[]; }
export default function ModulePlaceholder({ title, description, capabilities }: Props) {
  return (
    <Stack spacing={2}>
      <Typography variant="h4">{title}</Typography>
      <Card><CardContent sx={{ p: 3 }}>
        <Chip label="Workspace planned" color="info" size="small" />
        <Typography variant="h5" sx={{ mt: 2 }}>Welcome to {title}</Typography>
        <Typography color="text.secondary" sx={{ mt: 1, maxWidth: 780 }}>{description}</Typography>
        <Typography fontWeight={800} sx={{ mt: 3 }}>Planned capabilities</Typography>
        <List>
          {capabilities.map((item) => <ListItem key={item} disableGutters>
            <ListItemIcon sx={{ minWidth: 34, color: 'success.main' }}><CheckCircleOutlineRoundedIcon fontSize="small" /></ListItemIcon>
            <ListItemText primary={item} primaryTypographyProps={{ fontSize: 13 }} />
          </ListItem>)}
        </List>
        <Typography color="text.secondary" fontSize={11}>This screen is a navigation placeholder. API integration and operational workflows will be added in later frontend modules.</Typography>
      </CardContent></Card>
    </Stack>
  );
}