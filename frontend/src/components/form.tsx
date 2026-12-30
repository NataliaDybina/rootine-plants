import type {ComponentProps, ReactNode} from "react";

type FormFieldProps = {
    label: string
    htmlFor: string
    optional?: boolean
    error?: string
    children: ReactNode
}

export function FormField({label, htmlFor, optional = false, error, children}: Readonly<FormFieldProps>) {
    return (
        <div className="flex flex-col gap-1.5">
            <label htmlFor={htmlFor} className="text-sm font-semibold">
                {label}
                {optional && <span className="font-normal text-ink-soft"> (optional)</span>}
            </label>
            {children}
            {error && <p className="text-sm text-danger">{error}</p>}
        </div>
    )
}

export function TextInput({className = "", ...props}: Readonly<ComponentProps<"input">>) {
    return (
        <input {...props}
               className={`h-11.5 rounded-xl border border-card-border bg-white px-3 text-base ${className}`}/>
    )
}

type ChoiceGroupProps = {
    legend: string
    columns: 2 | 4
    optional?: boolean
    error?: string
    children: ReactNode
}

export function ChoiceGroup({legend, columns, optional = false, error, children}: Readonly<ChoiceGroupProps>) {
    return (
        <fieldset>
            <legend className="mb-2 text-sm font-semibold">
                {legend}
                {optional && <span className="font-normal text-ink-soft"> (optional)</span>}
            </legend>
            <div className={`grid gap-2 ${columns === 4 ? "grid-cols-4" : "grid-cols-2"}`}>
                {children}
            </div>
            {error && <p className="mt-1.5 text-sm text-danger">{error}</p>}
        </fieldset>
    )
}

type ChoiceOptionProps = ComponentProps<"input"> & { children: ReactNode }

export function ChoiceOption({children, ...props}: Readonly<ChoiceOptionProps>) {
    return (
        <label className="cursor-pointer">
            <input type="radio" {...props} className="peer sr-only"/>
            <span className="flex min-h-11 items-center justify-center rounded-xl border border-card-border bg-white px-2 py-1
                             text-center text-sm font-medium text-ink
                             peer-checked:border-primary peer-checked:bg-primary peer-checked:text-white
                             peer-focus-visible:ring-2 peer-focus-visible:ring-primary">
                {children}
            </span>
        </label>
    )
}
