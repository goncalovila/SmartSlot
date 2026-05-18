import ReactDOM from 'react-dom/client'
import './styles/index.css'
import App from './App.tsx'
import { StrictMode } from 'react'
import { BrowserRouter } from "react-router-dom";

ReactDOM.createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>
)