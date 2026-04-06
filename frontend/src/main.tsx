import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App';
import './App.css';
import { Toaster } from 'react-hot-toast';

ReactDOM.createRoot(document.getElementById('root'y)!).render(
  <React.StrictMode>
    <App />
    <Toaster position="top-right" />
  </React.StrictMode>
);
