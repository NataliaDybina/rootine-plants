type HomePageProps = {
    onLogout: () => void;
}
export default function HomePage({onLogout}: Readonly<HomePageProps>) {
    return (
        <main className="min-h-screen bg-cream p-6 md:p-12">
            <h1 className="text-3xl font-bold text-leaf md:text-5xl">Rootine</h1>
            <p className="mt-2 text-soil">Your plants, on schedule.</p>
            <button onClick={onLogout}>Logout</button>
        </main>
    )
}
