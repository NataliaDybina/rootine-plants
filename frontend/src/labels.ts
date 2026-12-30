import type {Location, WindowDirection, WindowDistance} from "./types.ts";

export const LOCATIONS: Location[] = ["INDOOR", "OUTDOOR"]

export const locationLabels: Record<Location, string> = {
    INDOOR: "Indoor",
    OUTDOOR: "Outdoor"
}

export const WINDOW_DIRECTIONS: WindowDirection[] = ["NORTH", "EAST", "SOUTH", "WEST"]

export const windowDirectionLabels: Record<WindowDirection, string> = {
    NORTH: "North",
    EAST: "East",
    SOUTH: "South",
    WEST: "West"
}

export const WINDOW_DISTANCES: WindowDistance[] = ["AT_WINDOW", "UNDER_1M", "ONE_TO_TWO_M", "OVER_2M"]

export const windowDistanceLabels: Record<WindowDistance, string> = {
    AT_WINDOW: "Right at the window",
    UNDER_1M: "Less than 1 m",
    ONE_TO_TWO_M: "1–2 m",
    OVER_2M: "More than 2 m"
}
