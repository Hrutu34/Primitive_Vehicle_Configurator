import React from 'react'

type Props = { children: React.ReactNode }

type State = { hasError: boolean; error?: Error }

export default class ErrorBoundary extends React.Component<Props, State> {
  constructor(props: Props) {
    super(props)
    this.state = { hasError: false }
  }

  static getDerivedStateFromError(error: Error) {
    return { hasError: true, error }
  }

  componentDidCatch(error: Error, info: any) {
    // Log to console and can be extended to send to reporting
    console.error('ErrorBoundary caught', error, info)
  }

  render() {
    if (this.state.hasError) {
      return (
        <div style={{padding:24, color:'#fff', background:'#1f2937', minHeight:'100vh', display:'flex', alignItems:'center', justifyContent:'center'}}>
          <div>
            <h2 style={{margin:0}}>Application Error</h2>
            <pre style={{whiteSpace:'pre-wrap', marginTop:12}}>{String(this.state.error)}</pre>
          </div>
        </div>
      )
    }

    return this.props.children
  }
}
