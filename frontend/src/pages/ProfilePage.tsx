import type {User} from "../types.ts";
import {useOutletContext} from "react-router";

type ProfilePageProps = {
    onLogout: () => void;
}

export default function ProfilePage({onLogout}: Readonly<ProfilePageProps>) {
    const user = useOutletContext<User>()
    return (
        <main className="flex min-h-screen flex-col gap-4 bg-page p-5 text-ink">
            <h1 className="text-2xl font-semibold">Profile</h1>

            <section className="flex items-center gap-3.5 rounded-2xl bg-white p-4">
                <img src={user.avatarUrl} alt="" className="size-13 rounded-full bg-leaf-light"/>
                <div>
                    <p className="font-semibold">{user.username}</p>
                    <p className="text-sm text-ink-soft">Signed in with GitHub</p>
                </div>
            </section>

            <button type="button" onClick={onLogout}
                    className="min-h-12 rounded-xl border border-danger-border bg-white font-semibold text-danger">
                Log out
            </button>
        </main>
    )
}
