import {Navigate, Outlet} from "react-router";
import type {User} from "./types.ts";


type ProtectedRouteProps = {
    user: User | undefined | null
}
export default function ProtectedRoute(props: Readonly<ProtectedRouteProps>) {
    if (props.user === undefined) {
        return <h3>Loading...</h3>
    }
    return (
        props.user ? <Outlet context={props.user}/> : <Navigate to={"/login"}/>
    )
}
