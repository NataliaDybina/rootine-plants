import {useSearchParams} from "react-router";

export default function LoginPage() {
    const [searchParams] = useSearchParams()
    const loginFailed = searchParams.has("error")

    return (
        <main className="flex min-h-screen flex-col justify-center gap-6 bg-page p-5 text-ink">
            <h1 className="text-3xl font-semibold">Rootine</h1>

            {loginFailed && (
                <p role="alert" className="rounded-xl border border-danger-border bg-white p-4 text-danger">
                    Login didn't work. Please try again.
                </p>
            )}

            <a href="/oauth2/authorization/github"
               className="flex min-h-12 items-center justify-center rounded-xl bg-primary font-semibold text-white">
                Log in with GitHub
            </a>
        </main>
    )
}
