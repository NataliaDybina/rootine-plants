import {Link, useNavigate, useParams} from "react-router";
import {Card, Chip} from "../components/ui.tsx";
import {useEffect, useState} from "react";
import axios, {type AxiosError} from "axios";
import type {Plant} from "../types.ts";
import {locationLabels, windowDirectionLabels, windowDistanceLabels} from "../labels.ts";
import {formatInterval, formatLastWatered, formatNextWatering} from "../dates.ts";
import ConfirmModal from "../components/ConfirmModal.tsx";
import {type ProblemDetailResponse} from "../api.ts";

export default function PlantDetailsPage() {
    const {id: plantId} = useParams();
    const navigate = useNavigate()
    const [plant, setPlant] = useState<Plant | undefined>(undefined);
    const [error, setError] = useState<"notFound" | "failed">()
    const [confirmOpen, setConfirmOpen] = useState(false)
    const [deleting, setDeleting] = useState(false)
    const [deleteFailed, setDeleteFailed] = useState(false)

    useEffect(() => {
        axios.get(`/api/plants/${plantId}`)
            .then(response => setPlant(response.data))
            .catch(error => {
                if (error.response?.status === 404) {
                    setError("notFound");
                } else {
                    setError("failed");
                }
                console.log("Loading plant failed:", error)
            })
    }, [plantId]);

    function deletePlant() {
        setDeleting(true)
        setDeleteFailed(false)
        axios.delete(`/api/plants/${plantId}`)
            .then(() => {
                void navigate(`/plants`)
            })
            .catch((error: AxiosError<ProblemDetailResponse>) => {
                if (error.response?.status === 404) {
                    setPlant(undefined)
                    setConfirmOpen(false)
                    setError("notFound");

                } else {
                    setDeleteFailed(true);
                }
                console.log("Deleting the plant failed:", error.response?.status)
            })
            .finally(() => setDeleting(false))
    }

    return (
        <main className="flex min-h-screen flex-col gap-4 bg-page px-5 pt-5 pb-8 text-ink">
            <header className="flex items-center justify-between">
                <Link to="/plants" className="flex min-h-11 items-center font-medium text-primary">← Plants</Link>
                {plant && <Link to={`/plants/${plantId}/edit`}
                                className="flex min-h-11 items-center font-medium text-primary">Edit</Link>}
            </header>

            {!error && plant === undefined && <p className="text-ink-soft">Loading…</p>}

            {error === "notFound" &&
                <section className="mt-10 flex flex-col items-center gap-4 text-center">
                    <p className="text-lg font-semibold">Plant not found</p>
                    <p className="text-ink-soft">It may have been deleted.</p>
                    <Link to="/plants"
                          className="flex min-h-12 items-center rounded-xl bg-primary px-6 font-semibold text-white">
                        Back to my plants
                    </Link>
                </section>}

            {error === "failed" &&
                <p className="text-danger">Could not load the plant. Please try again later.</p>}

            {plant !== undefined && <>
                <div className="flex items-center gap-3.5">
                    <div
                        className="flex size-16 shrink-0 items-center justify-center rounded-2xl bg-leaf-light text-3xl">
                        🌿
                    </div>
                    <div className="min-w-0">
                        <h1 className="text-2xl font-semibold break-words">{plant.name}</h1>
                        {plant.species && <p className="font-serif text-ink-soft italic">{plant.species}</p>}
                    </div>
                </div>

                <div className="flex flex-wrap gap-1.5">
                    <Chip>{plant.room ? `${locationLabels[plant.location]} · ${plant.room}` : locationLabels[plant.location]}</Chip>
                    <Chip>{windowDirectionLabels[plant.windowDirection]} window</Chip>
                    {plant.windowDistance && <Chip>{windowDistanceLabels[plant.windowDistance]}</Chip>}
                </div>

                <Card title="Watering">
                    <dl className="grid grid-cols-2 gap-y-2 text-sm">
                        <dt className="text-ink-soft">Last watered</dt>
                        <dd className="text-right font-medium">{formatLastWatered(plant.lastWateredAt)}</dd>
                        <dt className="text-ink-soft">Next watering</dt>
                        <dd className="text-right font-medium">{formatNextWatering(plant.nextWateringAt)}</dd>
                        <dt className="text-ink-soft">Interval</dt>
                        <dd className="text-right font-medium">{formatInterval(plant.wateringIntervalDays)}</dd>
                    </dl>
                </Card>

                {plant.notes && <Card title="Notes">
                    <p className="text-sm whitespace-pre-line text-ink-soft">{plant.notes}</p>
                </Card>}

                <Card title="Care plan">
                    <p className="text-sm text-ink-soft">The AI care plan will appear here.</p>
                </Card>

                <Card title="Watering history">
                    <p className="text-sm text-ink-soft">No waterings yet.</p>
                </Card>

                <button type="button" onClick={() => setConfirmOpen(true)}
                        className="min-h-12 rounded-xl border border-danger-border bg-white font-semibold text-danger">
                    Delete plant
                </button>

                <ConfirmModal open={confirmOpen}
                              title={`Delete ${plant.name}?`}
                              message="The plant and its watering history will be deleted. This can't be undone."
                              confirmLabel="Delete"
                              busy={deleting}
                              error={deleteFailed ? "Could not delete the plant. Please try again." : undefined}
                              onConfirm={deletePlant}
                              onCancel={() => setConfirmOpen(false)}/>
            </>}
        </main>
    )
}
