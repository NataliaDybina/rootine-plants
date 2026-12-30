import type {AxiosError} from "axios";
import type {FieldErrors} from "./types.ts";

export type ProblemDetailResponse = {
    errors?: FieldErrors
}

// Field errors of a 400 response, or undefined for any other error.
export function fieldErrorsOf(error: AxiosError<ProblemDetailResponse>): FieldErrors | undefined {
    return error.response?.status === 400 ? error.response.data?.errors : undefined
}
