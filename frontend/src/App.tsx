import React from 'react'
import Viewer from './components/Viewer'
import ConfigPanel from './components/ConfigPanel'

export default function App() {
  React.useEffect(() => {
    console.log('[frontend] App mounted')
  }, [])
  return (
    <div className="min-h-screen bg-gradient-to-b from-[#071028] to-[#0b1220] text-white">
      <header className="p-4 flex items-center justify-between">
        <div className="text-2xl font-semibold">Primitive Vehicle Configurator</div>
        <nav className="space-x-4">
          <button className="py-2 px-4 bg-white/5 rounded-md">Browse</button>
          <button className="py-2 px-4 bg-white/5 rounded-md">My Builds</button>
        </nav>
      </header>

      <main className="p-4 grid grid-cols-12 gap-4">
        <section className="col-span-8 h-[720px] rounded-lg overflow-hidden shadow-xl">
          <Viewer />
        </section>
        <aside className="col-span-4 p-4 bg-white/5 rounded-lg h-[720px]">
          <ConfigPanel />
        </aside>
      </main>

      <footer className="p-6 text-center text-sm text-white/60">© Primitive Automotive — Demo</footer>
    </div>
  )
}
