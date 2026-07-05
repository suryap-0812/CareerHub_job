/**
 * CareerHub — Application Entry Point
 * 
 * Mounts the React app to the DOM.
 * Imports the global design system stylesheet.
 */

import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';
import './styles/index.css';

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>
);
