import { useContext, useEffect, useState } from 'react'
import { RouterContext } from './RouterContext'

function RouterProvider({ children }) {
  const [path, setPath] = useState(window.location.pathname + window.location.search)

  useEffect(() => {
    const onPop = () => setPath(window.location.pathname + window.location.search)
    window.addEventListener('popstate', onPop)
    return () => window.removeEventListener('popstate', onPop)
  }, [])

  const navigate = (to) => {
    if (to === path) return
    window.history.pushState({}, '', to)
    setPath(to)
  }

  return (
    <RouterContext.Provider value={{ path, navigate }}>
      {children}
    </RouterContext.Provider>
  )
}

function useRouter() {
  return useContext(RouterContext)
}

function Route({ path, element }) {
  const { path: current } = useRouter()
  const currentPath = current.split('?')[0]

  if (path === '*') return element
  if (path === currentPath) return element

  const patternSegments = path.split('/').filter(Boolean)
  const currentSegments = currentPath.split('/').filter(Boolean)
  let match = false
  if (patternSegments.length === currentSegments.length) {
    match = patternSegments.every((seg, i) => seg.startsWith(':') || seg === currentSegments[i])
  }
  return match ? element : null
}

function Router({ children }) {
  return <RouterProvider>{children}</RouterProvider>
}

Router.Route = Route
Router.useRouter = useRouter

export default Router
