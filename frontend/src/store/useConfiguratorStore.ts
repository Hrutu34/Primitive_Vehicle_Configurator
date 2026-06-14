import { create } from 'zustand'

type State = {
  color: string
  setColor: (c: string) => void
}

const useConfiguratorStore = create<State>((set) => ({
  color: '#FFFFFF',
  setColor: (c) => set({ color: c }),
}))

export default useConfiguratorStore
