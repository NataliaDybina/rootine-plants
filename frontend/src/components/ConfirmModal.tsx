import {useEffect, useRef} from "react";

type ConfirmModalProps = {
    open: boolean
    title: string
    message: string
    confirmLabel: string
    busy: boolean
    error?: string
    onConfirm: () => void
    onCancel: () => void
}

export default function ConfirmModal({
                                         open,
                                         title,
                                         message,
                                         confirmLabel,
                                         busy,
                                         error,
                                         onConfirm,
                                         onCancel
                                     }: Readonly<ConfirmModalProps>) {
    const dialogRef = useRef<HTMLDialogElement>(null)

    useEffect(() => {
        const dialog = dialogRef.current
        if (open && !dialog?.open) {
            dialog?.showModal()
        } else if (!open && dialog?.open) {
            dialog?.close()
        }
    }, [open])

    return (
        <dialog ref={dialogRef} onClose={onCancel}
                className="m-auto w-[min(22rem,calc(100%-2.5rem))] rounded-2xl bg-white p-5 text-ink backdrop:bg-black/40">
            <h2 className="text-lg font-semibold">{title}</h2>
            <p className="mt-2 text-sm text-ink-soft">{message}</p>
            {error && <p className="mt-2 text-sm text-danger">{error}</p>}
            <div className="mt-5 grid grid-cols-2 gap-2">
                <button type="button" onClick={onCancel} disabled={busy}
                        className="min-h-11 rounded-xl border border-card-border bg-white font-medium">
                    Cancel
                </button>
                <button type="button" onClick={onConfirm} disabled={busy}
                        className="min-h-11 rounded-xl bg-danger font-semibold text-white disabled:opacity-60">
                    {busy ? "Deleting…" : confirmLabel}
                </button>
            </div>
        </dialog>
    )
}
