import { create } from 'zustand'

type State = {
  color: string
  selections: Record<string, string>
  price: { base?: number; total?: number; breakdown?: Record<string, number> } | null
  setColor: (c: string) => void
  setSelection: (k: string, v: string) => void
  fetchPrice: (vehicleId: string) => Promise<void>
}

const useConfiguratorStore = create<State>((set, get) => ({
  color: '#FFFFFF',
  selections: {},
  price: null,
  setColor: (c) => set({ color: c, selections: { ...get().selections, color: c } }),
  setSelection: (k, v) => set({ selections: { ...get().selections, [k]: v } }),
  fetchPrice: async (vehicleId: string) => {
    const body = { vehicleId, selections: get().selections }
    try {
      const res = await fetch('/api/configurations/price', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })
      if (!res.ok) throw new Error('pricing error')
      const data = await res.json()
      set({ price: data })
    } catch (e) {
      console.error('price fetch failed', e)
    }
  }
  ,
  saveConfig: async (vehicleId: string) => {
    const body = { vehicleId, selections: get().selections }
    try {
      const res = await fetch('/api/configurations', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })
      if (!res.ok) throw new Error('save error')
      const data = await res.json()
      return data
    } catch (e) {
      console.error('save failed', e)
      return null
    }
  }
}))

export default useConfiguratorStore
