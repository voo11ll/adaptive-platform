import type { ReactNode } from 'react'

type NavButtonProps = {
  icon: ReactNode
  label: string
  active: boolean
  onClick: () => void
}

export function NavButton({ icon, label, active, onClick }: NavButtonProps) {
  return (
    <button className={active ? 'nav-button active' : 'nav-button'} onClick={onClick}>
      {icon}
      {label}
    </button>
  )
}
