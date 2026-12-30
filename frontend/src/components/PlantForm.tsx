import type {FieldErrors, Location, Plant, PlantRequest, WindowDirection, WindowDistance} from "../types.ts";
import {type SubmitEvent, useState} from "react";
import {ChoiceGroup, ChoiceOption, FormField, TextInput} from "./form.tsx";
import {
    locationLabels,
    LOCATIONS,
    WINDOW_DIRECTIONS,
    WINDOW_DISTANCES,
    windowDirectionLabels,
    windowDistanceLabels
} from "../labels.ts";

type PlantFormProps = {
    initialPlant?: Plant          // undefined = add, filled = edit
    errors: FieldErrors
    saving: boolean
    saveFailed: boolean
    submitLabel: string           // "Save plant" / "Save changes"
    onSubmit: (plant: PlantRequest) => void
}

// Reads a text field from the form; empty or missing fields become null instead of "".
function readText(form: FormData, key: string): string | null {
    const value = form.get(key)
    return typeof value === "string" && value.trim() !== "" ? value.trim() : null
}

export default function PlantForm({
                                      initialPlant,
                                      errors,
                                      saving,
                                      saveFailed,
                                      submitLabel,
                                      onSubmit
                                  }: Readonly<PlantFormProps>) {
    const [location, setLocation] = useState<Location | undefined>(initialPlant?.location);

    function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault()
        const form = new FormData(event.currentTarget)
        onSubmit({
            name: readText(form, "name") ?? "",
            species: readText(form, "species"),
            location: readText(form, "location") as Location | null,
            room: readText(form, "room"),
            windowDirection: readText(form, "windowDirection") as WindowDirection | null,
            windowDistance: readText(form, "windowDistance") as WindowDistance | null,
            notes: readText(form, "notes"),
            lastWateredAt: null
        })
    }

    return (
        <form className="flex flex-col gap-5" onSubmit={handleSubmit}>
            <FormField label="Name" htmlFor="name" error={errors.name && "Please enter a name."}>
                <TextInput id="name" name="name" placeholder="Kitchen Monstera"
                           defaultValue={initialPlant?.name ?? ""}/>
            </FormField>

            <FormField label="Species" htmlFor="species" optional error={errors.species?.[0]}>
                <TextInput id="species" name="species" placeholder="Monstera deliciosa"
                           className="font-serif italic" defaultValue={initialPlant?.species ?? ""}/>
            </FormField>

            <ChoiceGroup legend="Where does it live?" columns={2}
                         error={errors.location && "Please choose where the plant lives."}>
                {LOCATIONS.map(value => (
                    <ChoiceOption key={value} name="location" value={value}
                                  defaultChecked={initialPlant?.location === value}
                                  onChange={() => setLocation(value)}>
                        {locationLabels[value]}
                    </ChoiceOption>
                ))}
            </ChoiceGroup>

            <FormField label="Room" htmlFor="room" optional error={errors.room?.[0]}>
                <TextInput id="room" name="room" placeholder="Kitchen" defaultValue={initialPlant?.room ?? ""}/>
            </FormField>

            <ChoiceGroup legend="Window direction" columns={4}
                         error={errors.windowDirection && "Please choose a window direction."}>
                {WINDOW_DIRECTIONS.map(direction => (
                    <ChoiceOption key={direction} name="windowDirection" value={direction}
                                  defaultChecked={initialPlant?.windowDirection === direction}>
                        {windowDirectionLabels[direction]}
                    </ChoiceOption>
                ))}
            </ChoiceGroup>

            {location === "INDOOR" && (
                <ChoiceGroup legend="Distance from the window" columns={2} optional
                             error={errors.windowDistance?.[0]}>
                    {WINDOW_DISTANCES.map(distance => (
                        <ChoiceOption key={distance} name="windowDistance" value={distance}
                                      defaultChecked={initialPlant?.windowDistance === distance}>
                            {windowDistanceLabels[distance]}
                        </ChoiceOption>
                    ))}
                </ChoiceGroup>
            )}

            <FormField label="Notes" htmlFor="notes" optional error={errors.notes?.[0]}>
                    <textarea id="notes" name="notes" rows={2} placeholder="Gift from Anna, bought in May"
                              defaultValue={initialPlant?.notes ?? ""}
                              className="resize-none rounded-xl border border-card-border bg-white px-3 py-2.5 text-base"/>
            </FormField>

            {saveFailed && <p className="text-danger">Could not save the plant. Please try again.</p>}

            <button type="submit" disabled={saving}
                    className="min-h-13 rounded-2xl bg-primary text-base font-semibold text-white disabled:opacity-60">
                {saving ? "Saving…" : submitLabel}
            </button>
        </form>
    )
}
