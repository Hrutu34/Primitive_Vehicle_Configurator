import React, { Suspense, useRef } from 'react'
import { Canvas, useFrame } from '@react-three/fiber'
import { OrbitControls, Environment, Html } from '@react-three/drei'
import { Mesh } from 'three'
import useConfiguratorStore from '../store/useConfiguratorStore'

function CarMesh() {
  const mesh = useRef<Mesh | null>(null)
  const color = useConfiguratorStore((s) => s.color)

  useFrame(({ clock }) => {
    if (mesh.current) mesh.current.rotation.y = Math.sin(clock.elapsedTime * 0.2) * 0.05
  })

  return (
    <mesh ref={mesh} position={[0, -0.5, 0]} castShadow>
      <boxGeometry args={[2.4, 0.6, 1.2]} />
      <meshStandardMaterial color={color} metalness={0.6} roughness={0.25} />
      <mesh position={[0, -0.55, 0]}>
        <boxGeometry args={[2.6, 0.1, 1.4]} />
        <meshStandardMaterial color="#111827" />
      </mesh>
    </mesh>
  )
}

export default function Viewer() {
  return (
    <Canvas camera={{ position: [3, 1.2, 3], fov: 45 }} shadows>
      <ambientLight intensity={0.5} />
      <directionalLight position={[5, 10, 7]} intensity={1} castShadow />
      <Suspense fallback={<Html>Loading 3D...</Html>}>
        <Environment preset="sunset" />
        <CarMesh />
      </Suspense>
      <OrbitControls enablePan enableZoom enableRotate />
    </Canvas>
  )
}
