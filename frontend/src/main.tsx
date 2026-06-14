import React from 'react'
import { createRoot } from 'react-dom/client'
import App from './App'
import './index.css'
import ErrorBoundary from './ErrorBoundary'

console.log('[frontend] main.tsx executing')
const rootEl = document.getElementById('root')
const staticFallback = document.getElementById('static-fallback')

if (rootEl) {
  createRoot(rootEl).render(
    <React.StrictMode>
      <ErrorBoundary>
        <App />
      </ErrorBoundary>
    </React.StrictMode>
  )
  console.log('[frontend] createRoot.render called')
  // remove static fallback once app mounts
  if (staticFallback && staticFallback.parentNode) staticFallback.parentNode.removeChild(staticFallback)
} else {
  console.error('Root element not found')
}
