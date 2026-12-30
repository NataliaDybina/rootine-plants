import PlantForm from "../components/PlantForm.tsx";
import {Link, useNavigate, useParams} from "react-router";
import {useEffect, useState} from "react";
import axios, {type AxiosError} from "axios";
import type {FieldErrors, Plant, PlantRequest} from "../types.ts";
import {fieldErrorsOf, type ProblemDetailResponse} from "../api.ts";

export default function EditPlantPage() {
    const {id} = useParams();
    const navigate = useNavigate();

    const [plant, setPlant] = useState<Plant | undefined>(undefined);
    const [loadError, setLoadError] = useState<"notFound" | "failed">()

    const [errors, setErrors] = useState<FieldErrors>({});
    const [saveFailed, setSaveFailed] = useState<boolean>(false);
    const [saving, setSaving] = useState<boolean>(false);

    useEffect(() => {
        axios.get<Plant>(`/api/plants/${id}`)
            .then(response => setPlant(response.data))
            .catch(error => {
                setLoadError(error.response?.status === 404 ? "notFound" : "failed");
            })
    }, [id])

    function updatePlant(changedPlant: PlantRequest) {
        setSaving(true)
        setErrors({})
        setSaveFailed(false)
        axios.put(`/api/plants/${id}`, changedPlant)
            .then(() => {
                void navigate(`/plants/${id}`)
            })
            .catch((error: AxiosError<ProblemDetailResponse>) => {
                const fieldErrors = fieldErrorsOf(error)
                if (fieldErrors) {
                    setErrors(fieldErrors)
                } else {
                    setSaveFailed(true)
                }
                console.log("Updating the plant failed:", error.response?.status)
            })
            .finally(() => setSaving(false))
    }

    return (
        <main className="flex min-h-screen flex-col gap-5 bg-page px-5 pt-5 pb-8 text-ink">
            <header className="flex items-center justify-between">
                <Link to={`/plants/${id}`} className="flex min-h-11 items-center font-medium text-primary">Cancel</Link>
                <h1 className="font-semibold">Edit plant</h1>
                <span className="w-13" aria-hidden="true"/>
            </header>

            {!plant && !loadError && <p className="text-ink-soft">Loading…</p>}
            {loadError === "notFound" && <p className="text-ink-soft">Plant not found. It may have been deleted.</p>}
            {loadError === "failed" && <p className="text-danger">Could not load the plant. Please try again later.</p>}

            {/* Rendered only after loading: defaultValue is read on the first render only. */}
            {plant && (
                <PlantForm initialPlant={plant} errors={errors} saving={saving} saveFailed={saveFailed}
                           submitLabel="Save changes" onSubmit={updatePlant}/>
            )}
        </main>
    )
}
