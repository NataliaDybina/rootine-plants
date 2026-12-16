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
    windowDistance: WindowDistance
    notes: string | null
    wateringIntervalDays: number
    lastWateredAt: string | null   // Java Instant arrives as an ISO string
    nextWateringAt: string | null
    createdAt: string | null
}
