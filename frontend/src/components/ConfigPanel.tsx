import React from 'react'
import useConfiguratorStore from '../store/useConfiguratorStore'
import { motion } from 'framer-motion'

const colors = ['#FFFFFF', '#1F2937', '#6B7280', '#F59E0B', '#B91C1C']

export default function ConfigPanel() {
  const color = useConfiguratorStore((s) => s.color)
  const setColor = useConfiguratorStore((s) => s.setColor)
  const setSelection = useConfiguratorStore((s) => s.setSelection)
  const fetchPrice = useConfiguratorStore((s) => s.fetchPrice)
  const price = useConfiguratorStore((s) => s.price)
  const saveConfig = useConfiguratorStore((s) => s.saveConfig)
  const [savedId, setSavedId] = React.useState<string | null>(null)

  const handleWheel = (k: string) => {
    setSelection('wheels', k)
    fetchPrice('vehicle-demo')
  }

  return (
    <div className="space-y-6">
      <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }}>
        <h3 className="text-lg font-semibold">Exterior Color</h3>
        <div className="mt-3 flex gap-3">
          {colors.map((c) => (
            <button
              key={c}
              onClick={() => { setColor(c); setSelection('color', c); fetchPrice('vehicle-demo') }}
              className={`w-10 h-10 rounded-full border-2 ${color === c ? 'border-white' : 'border-white/20'}`}
              style={{ background: c }}
            />
          ))}
        </div>
      </motion.div>

      <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1, transition: { delay: 0.1 } }}>
        <h3 className="text-lg font-semibold">Wheels</h3>
        <div className="mt-3 grid gap-2">
          <button onClick={() => handleWheel('18in')} className="w-full py-2 bg-white/5 rounded-md text-left px-3">18in Standard</button>
          <button onClick={() => handleWheel('20in')} className="w-full py-2 bg-white/5 rounded-md text-left px-3">20in Sport (+$2,500)</button>
          <button onClick={() => handleWheel('21in')} className="w-full py-2 bg-white/5 rounded-md text-left px-3">21in Aero (+$3,900)</button>
        </div>
      </motion.div>

      <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1, transition: { delay: 0.2 } }}>
        <h3 className="text-lg font-semibold">Interior</h3>
        <div className="mt-3 grid gap-2">
          <button onClick={() => { setSelection('interior', 'cloth'); fetchPrice('vehicle-demo') }} className="w-full py-2 bg-white/5 rounded-md text-left px-3">Cloth</button>
          <button onClick={() => { setSelection('interior', 'leather'); fetchPrice('vehicle-demo') }} className="w-full py-2 bg-white/5 rounded-md text-left px-3">Leather (+$1,200)</button>
        </div>
      </motion.div>
      <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1, transition: { delay: 0.3 } }}>
        <h3 className="text-lg font-semibold">Packages</h3>
        <div className="mt-3 grid gap-2">
          <button onClick={() => { setSelection('package', 'tech'); fetchPrice('vehicle-demo') }} className="w-full py-2 bg-white/5 rounded-md text-left px-3">Tech Package (+$1,800)</button>
          <button onClick={() => { setSelection('package', 'sport'); fetchPrice('vehicle-demo') }} className="w-full py-2 bg-white/5 rounded-md text-left px-3">Sport Package (+$3,200)</button>
        </div>
      </motion.div>

      <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1, transition: { delay: 0.4 } }}>
        <h3 className="text-lg font-semibold">Accessories</h3>
        <div className="mt-3 grid gap-2">
          <button onClick={() => { setSelection('accessory', 'roof_rack'); fetchPrice('vehicle-demo') }} className="w-full py-2 bg-white/5 rounded-md text-left px-3">Roof Rack (+$250)</button>
          <button onClick={() => { setSelection('accessory', 'cargo_mat'); fetchPrice('vehicle-demo') }} className="w-full py-2 bg-white/5 rounded-md text-left px-3">Cargo Mat (+$120)</button>
        </div>
      </motion.div>

      <div className="mt-6 text-sm text-white/70">Price: <span className="font-medium">{price ? `$${price.total?.toFixed(2)}` : '—'}</span></div>
      <div className="mt-4">
        <button onClick={async () => { const r = await saveConfig('vehicle-demo'); if (r) setSavedId(r.id) }} className="px-4 py-2 bg-indigo-600 rounded-md">Save Configuration</button>
        {savedId && <div className="mt-2 text-sm text-green-400">Saved: {savedId}</div>}
      </div>
      {price && (
        <div className="text-xs text-white/60 mt-2">
          {Object.entries(price.breakdown || {}).map(([k, v]) => (
            <div key={k} className="flex justify-between"><span>{k}</span><span>${v.toFixed(2)}</span></div>
          ))}
        </div>
      )}
    </div>
  )
}
