import {Link} from "react-router";
import {useEffect, useState} from "react";
import type {Plant} from "../types.ts";
import axios from "axios";
import PlantCard from "../components/PlantCard.tsx";


export default function PlantListPage() {
    const [plants, setPlants] = useState<Plant[] | undefined>(undefined)
    const [loadFailed, setLoadFailed] = useState<boolean>(false);
    useEffect(() => {
        axios.get("/api/plants")
            .then(response => setPlants(response.data))
            .catch(error => {
                setLoadFailed(true);
                console.log("Loading plants failed:", error)
            })
    }, [])

    return (
        <main className="flex min-h-screen flex-col gap-4 bg-page px-5 pt-7 pb-4 text-ink">
            <header className="flex items-end justify-between">
                <h1 className="text-2xl font-semibold">My plants</h1>
                {plants && <span className="text-sm text-ink-soft">{plants.length} plants</span>}
            </header>

            {loadFailed && <p className="text-danger">Could not load your plants. Please try again later.</p>}
            {!loadFailed && plants === undefined && <p className="text-ink-soft">Loading…</p>}

            {plants?.length === 0 &&
                <section className="mt-10 flex flex-col items-center gap-4 text-center">
                    <p className="text-ink-soft">You have no plants yet</p>
                    <Link to="/plants/new"
                          className="flex min-h-12 items-center rounded-xl bg-primary px-6 font-semibold text-white">
                        Add your first plant
                    </Link>
                </section>}

            {plants && plants.length > 0 &&
                <ul className="flex flex-col gap-2.5">
                    {plants.map((plant: Plant) => (
                        <li key={plant.id}>
                            <PlantCard plant={plant}/>
                        </li>))}
                </ul>}
        </main>
    )
}
