export type User = { username: string; avatarUrl: string }

export type Location = "INDOOR" | "OUTDOOR"
export type WindowDirection = "NORTH" | "EAST" | "SOUTH" | "WEST"
export type WindowDistance = "AT_WINDOW" | "UNDER_1M" | "ONE_TO_TWO_M" | "OVER_2M"

export type Plant = {
    id: string
    name: string
    species: string | null
    location: Location
    room: string | null
    windowDirection: WindowDirection
    windowDistance: WindowDistance | null   // null for outdoor plants
    notes: string | null
    wateringIntervalDays: number | null     // comes with the AI care plan
    lastWateredAt: string | null   // Java Instant arrives as an ISO string
    nextWateringAt: string | null
    createdAt: string | null
}

// Fields can be null when the user leaves them empty; the backend validates the required ones.
export type PlantRequest = {
    name: string
    species: string | null
    location: Location | null
    room: string | null
    windowDirection: WindowDirection | null
    windowDistance: WindowDistance | null
    notes: string | null
    lastWateredAt: string | null
}

// Field name -> messages, from the backend's ProblemDetail ("errors" property)
export type FieldErrors = Record<string, string[]>
