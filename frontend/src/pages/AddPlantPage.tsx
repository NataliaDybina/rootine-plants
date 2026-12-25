import {useState} from "react";
import {Link, useNavigate} from "react-router";
import axios, {type AxiosError} from "axios";
import type {FieldErrors, PlantRequest} from "../types.ts";
import PlantForm from "../components/PlantForm.tsx";
import {fieldErrorsOf, type ProblemDetailResponse} from "../api.ts";

export default function AddPlantPage() {
    const navigate = useNavigate()
    const [errors, setErrors] = useState<FieldErrors>({})
    const [saveFailed, setSaveFailed] = useState(false)
    const [saving, setSaving] = useState(false)

    function createPlant(plant: PlantRequest) {
        setSaving(true)
        setErrors({})
        setSaveFailed(false)
        axios.post("/api/plants", plant)
            .then(() => {
                void navigate("/plants")
            })
            .catch((error: AxiosError<ProblemDetailResponse>) => {
                const fieldErrors = fieldErrorsOf(error)
                if (fieldErrors) {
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

            <PlantForm errors={errors} saving={saving} saveFailed={saveFailed} submitLabel="Save plant"
                       onSubmit={createPlant}/>

        </main>
    )
}
