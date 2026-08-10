import React, { useContext, useEffect, useState } from 'react'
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

  // debug
  React.useEffect(() => {
    console.debug('[Router] path changed ->', path)
  }, [path])

  return (
    <RouterContext.Provider value={{ path, navigate }}>
      {children}
    </RouterContext.Provider>
  )
}

function useRouter() {
  return useContext(RouterContext)
}

function matchPath(pattern, currentPath) {
  if (!pattern) return false
  if (pattern === '/') return currentPath === '/'
  const patternSegments = pattern.split('/').filter(Boolean)
  const currentSegments = currentPath.split('/').filter(Boolean)
  if (patternSegments.length !== currentSegments.length) return false
  return patternSegments.every((seg, i) => seg.startsWith(':') || seg === currentSegments[i])
}

function Route({ path, element }) {
  // Route remains a thin helper but matching is handled by the Router component.
  const { path: current } = useRouter()
  const currentPath = current.split('?')[0]
  const isWildcard = path === '*'
  const isDirect = path === currentPath
  const isPattern = matchPath(path, currentPath)
  const isMatch = isWildcard ? true : (isDirect || isPattern)

  if (!isMatch) return null
  return (
    <div data-routed-path={path} className="p-2 border-l-4 border-indigo-200">
      <div style={{fontSize:12, color:'#6b7280', marginBottom:6}}>ROUTE: {path}</div>
      {element}
    </div>
  )
}

function RouteSwitcher({ routeChildren }) {
  const { path: current } = useRouter()
  const currentPath = current.split('?')[0]

  // Find first non-wildcard match
  let matched = null
  let matchedPath = null
  for (const c of routeChildren) {
    const p = c.props && c.props.path
    if (!p || p === '*') continue
    if (p === currentPath || matchPath(p, currentPath)) {
      matched = c.props.element
      matchedPath = p
      break
    }
  }

  // fallback to wildcard
  if (!matched) {
    const wildcard = routeChildren.find((c) => c.props && c.props.path === '*')
    matched = wildcard ? wildcard.props.element : null
    matchedPath = wildcard ? wildcard.props.path : null
  }

  return matched ? (
    <div data-routed-path={matchedPath}>
      {matched}
    </div>
  ) : null
}

function Router({ children }) {
  const childrenArr = React.Children.toArray(children)

  // Split layout children (non-Route) and route children
  const routeChildren = childrenArr.filter((c) => c && c.props && Object.prototype.hasOwnProperty.call(c.props, 'path'))
  const layoutChildren = childrenArr.filter((c) => !(c && c.props && Object.prototype.hasOwnProperty.call(c.props, 'path')))

  return (
    <RouterProvider>
      {layoutChildren}
      <RouteSwitcher routeChildren={routeChildren} />
    </RouterProvider>
  )
}

Router.Route = Route
Router.useRouter = useRouter

export default Router
