// Date and interval texts shared by the plant list and the details page.

// e.g. "Wed 16 Dec"
export function formatShortDate(date: string): string {
    return new Date(date).toLocaleDateString("en-GB", {weekday: "short", day: "numeric", month: "short"})
}

// A plant without a next watering date has never been watered, so it is due today.
export function formatNextWatering(date: string | null): string {
    return date === null ? "Water today" : formatShortDate(date)
}

export function formatLastWatered(date: string | null): string {
    return date === null ? "Never" : formatShortDate(date)
}

export function formatInterval(days: number | null): string {
    if (days === null) {
        return "Not set yet"
    }
    return days === 1 ? "Every day" : `Every ${days} days`
}
