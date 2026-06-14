# Frontend - Primitive Vehicle Configurator

This is a Vite + React + TypeScript frontend scaffold for the 3D car configurator.

Features

- React 19+ (TypeScript)
- Vite dev server
- Tailwind CSS
- React Three Fiber + Drei for 3D viewer
- Zustand for local configurator state
- Framer Motion + GSAP available for motion

Quick start

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173

Notes

- The viewer currently uses a simple placeholder mesh; replace with GLB assets in `/public/assets` and update the `Viewer` component to load with `useGLTF`.
- I can add React Query, Axios services, and a full catalog UI next.
