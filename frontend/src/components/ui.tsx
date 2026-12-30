import type {ReactNode} from "react";

type CardProps = {
    title: string
    children: ReactNode
}

export function Card({title, children}: Readonly<CardProps>) {
    return (
        <section className="flex flex-col gap-3 rounded-2xl bg-white p-4">
            <h2 className="text-lg font-semibold">{title}</h2>
            {children}
        </section>
    )
}

export function Chip({children}: Readonly<{ children: ReactNode }>) {
    return (
        <span className="rounded-xl bg-leaf-light px-2.5 py-1 text-xs text-primary">
            {children}
        </span>
    )
}
