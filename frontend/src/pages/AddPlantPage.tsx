import {type SubmitEvent, useState} from "react";
import {Link, useNavigate} from "react-router";
import axios, {type AxiosError} from "axios";
import {ChoiceGroup, ChoiceOption, FormField, TextInput} from "../components/form.tsx";
import {
    LOCATIONS,
    locationLabels,
    WINDOW_DIRECTIONS,
    WINDOW_DISTANCES,
    windowDirectionLabels,
    windowDistanceLabels
} from "../labels.ts";
import type {FieldErrors, Location, PlantRequest, WindowDirection, WindowDistance} from "../types.ts";

type ProblemDetailResponse = {
    errors?: FieldErrors
}

// Reads a text field from the form; empty or missing fields become null instead of "".
function readText(form: FormData, key: string): string | null {
    const value = form.get(key)
    return typeof value === "string" && value.trim() !== "" ? value.trim() : null
}

export default function AddPlantPage() {
    const navigate = useNavigate()
    const [location, setLocation] = useState<Location>()
    const [errors, setErrors] = useState<FieldErrors>({})
    const [saveFailed, setSaveFailed] = useState(false)
    const [saving, setSaving] = useState(false)

    function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault()
        const form = new FormData(event.currentTarget)
        const plant: PlantRequest = {
            name: readText(form, "name") ?? "",
            species: readText(form, "species"),
            location: readText(form, "location") as Location | null,
            room: readText(form, "room"),
            windowDirection: readText(form, "windowDirection") as WindowDirection | null,
            windowDistance: readText(form, "windowDistance") as WindowDistance | null,
            notes: readText(form, "notes"),
            lastWateredAt: null
        }

        setSaving(true)
        setErrors({})
        setSaveFailed(false)
        axios.post("/api/plants", plant)
            .then(() => {
                void navigate("/plants")
            })
            .catch((error: AxiosError<ProblemDetailResponse>) => {
                const fieldErrors = error.response?.data?.errors
                if (error.response?.status === 400 && fieldErrors) {
                    setErrors(fieldErrors)
                } else {
                    setSaveFailed(true)
                }
                console.log("Saving the plant failed:", error.response?.status)
            })
            .finally(() => setSaving(false))
    }

    return (
        <main className="flex min-h-screen flex-col gap-5 bg-page px-5 pt-5 pb-8 text-ink">
            <header className="flex items-center justify-between">
                <Link to="/plants" className="flex min-h-11 items-center font-medium text-primary">Cancel</Link>
                <h1 className="font-semibold">New plant</h1>
                <span className="w-13" aria-hidden="true"/>
            </header>

            <form className="flex flex-col gap-5" onSubmit={handleSubmit}>
                <FormField label="Name" htmlFor="name" error={errors.name?.[0]}>
                    <TextInput id="name" name="name" placeholder="Kitchen Monstera"/>
                </FormField>

                <FormField label="Species" htmlFor="species" optional error={errors.species?.[0]}>
                    <TextInput id="species" name="species" placeholder="Monstera deliciosa"
                               className="font-serif italic"/>
                </FormField>

                <ChoiceGroup legend="Where does it live?" columns={2} error={errors.location?.[0]}>
                    {LOCATIONS.map(value => (
                        <ChoiceOption key={value} name="location" value={value}
                                      onChange={() => setLocation(value)}>
                            {locationLabels[value]}
                        </ChoiceOption>
                    ))}
                </ChoiceGroup>

                <FormField label="Room" htmlFor="room" optional error={errors.room?.[0]}>
                    <TextInput id="room" name="room" placeholder="Kitchen"/>
                </FormField>

                <ChoiceGroup legend="Window direction" columns={4} error={errors.windowDirection?.[0]}>
                    {WINDOW_DIRECTIONS.map(direction => (
                        <ChoiceOption key={direction} name="windowDirection" value={direction}>
                            {windowDirectionLabels[direction]}
                        </ChoiceOption>
                    ))}
                </ChoiceGroup>

                {location === "INDOOR" && (
                    <ChoiceGroup legend="Distance from the window" columns={2} optional
                                 error={errors.windowDistance?.[0]}>
                        {WINDOW_DISTANCES.map(distance => (
                            <ChoiceOption key={distance} name="windowDistance" value={distance}>
                                {windowDistanceLabels[distance]}
                            </ChoiceOption>
                        ))}
                    </ChoiceGroup>
                )}

                <FormField label="Notes" htmlFor="notes" optional error={errors.notes?.[0]}>
                    <textarea id="notes" name="notes" rows={2} placeholder="Gift from Anna, bought in May"
                              className="resize-none rounded-xl border border-card-border bg-white px-3 py-2.5 text-base"/>
                </FormField>

                {saveFailed && <p className="text-danger">Could not save the plant. Please try again.</p>}

                <button type="submit" disabled={saving}
                        className="min-h-13 rounded-2xl bg-primary text-base font-semibold text-white disabled:opacity-60">
                    {saving ? "Saving…" : "Save plant"}
                </button>
            </form>
        </main>
    )
}
