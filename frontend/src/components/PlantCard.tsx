import type {Plant} from "../types.ts";
import {Link} from "react-router";

type PlantCardProps = {
    plant: Plant
}
export default function PlantCard({plant}: Readonly<PlantCardProps>) {
    return (<Link to={`/plants/${plant.id}`}
                  className="flex items-center gap-3 rounded-2xl bg-white px-3.5 py-3">
        <div className="flex size-11 shrink-0 items-center justify-center rounded-xl bg-leaf-light text-xl">
            🌿
        </div>

        <div className="min-w-0 flex-1">
            <p className="truncate font-semibold">{plant.name}</p>
            {plant.species && <p className="truncate font-serif text-sm text-ink-soft italic">{plant.species}</p>}
            {plant.room && <p className="mt-0.5 text-xs text-ink-soft">{plant.room}</p>}
        </div>

        <p className="shrink-0 text-right text-xs font-semibold text-ink-soft">
            {formatNextWatering(plant.nextWateringAt)}
        </p>
    </Link>)
}

function formatNextWatering(date: string | null) {
    if (date === null) {
        return "Water today"
    }
    return new Date(date).toLocaleDateString("en-GB", {weekday: "short", day: "numeric", month: "short"})
}
