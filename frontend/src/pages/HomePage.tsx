import {Link} from "react-router";

export default function HomePage() {
    return (
        <main className="min-h-screen bg-cream p-6 md:p-12">
            <h1 className="text-3xl font-bold text-leaf md:text-5xl">Rootine</h1>
            <p className="mt-2 text-soil">Your plants, on schedule.</p>
            <Link to="/profile">Profile</Link>
        </main>
    )
}
