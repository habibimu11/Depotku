import React from 'react';
import { createRoot } from 'react-dom/client';
import App from './app.jsx';
import './style.css';

createRoot(document.getElementById('root')).render(
  <React.StrictMode><App /></React.StrictMode>
);

// Service worker enables installable PWA behavior on supported Android browsers.
if ('serviceWorker' in navigator && import.meta.env.PROD) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('/sw.js').catch((error) => {
      console.error('Service worker registration failed:', error);
    });
  });
}
