import React from 'react'
import useConfiguratorStore from '../store/useConfiguratorStore'
import { motion } from 'framer-motion'

const colors = ['#FFFFFF', '#1F2937', '#6B7280', '#F59E0B', '#B91C1C']

export default function ConfigPanel() {
  const color = useConfiguratorStore((s) => s.color)
  const setColor = useConfiguratorStore((s) => s.setColor)

  return (
    <div className="space-y-6">
      <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }}>
        <h3 className="text-lg font-semibold">Exterior Color</h3>
        <div className="mt-3 flex gap-3">
          {colors.map((c) => (
            <button
              key={c}
              onClick={() => setColor(c)}
              className={`w-10 h-10 rounded-full border-2 ${color === c ? 'border-white' : 'border-white/20'}`}
              style={{ background: c }}
            />
          ))}
        </div>
      </motion.div>

      <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1, transition: { delay: 0.1 } }}>
        <h3 className="text-lg font-semibold">Wheels</h3>
        <div className="mt-3">
          <button className="w-full py-2 bg-white/5 rounded-md">18in Standard</button>
          <button className="w-full mt-2 py-2 bg-white/5 rounded-md">20in Sport (+$2,500)</button>
        </div>
      </motion.div>

      <div className="mt-6 text-sm text-white/70">Price: <span className="font-medium">$49,999</span></div>
    </div>
  )
}
