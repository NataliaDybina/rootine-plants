import './App.css'
import {Route, Routes, useNavigate} from 'react-router'
import LoginPage from './pages/LoginPage'
import axios from 'axios'
import {useEffect, useState} from "react";
import ProtectedRoute from "./ProtectedRoute.tsx";
import type {User} from "./types.ts";
import ProfilePage from "./pages/ProfilePage.tsx";
import PlantListPage from "./pages/PlantListPage.tsx";
import HomePage from "./pages/HomePage.tsx";
import AddPlantPage from "./pages/AddPlantPage.tsx";
import PlantDetailsPage from "./pages/PlantDetailsPage.tsx";
import EditPlantPage from "./pages/EditPlantPage.tsx";

function App() {

    const [user, setUser] = useState<User | undefined | null>(undefined)

    const loadUser = () => {
        axios.get("/api/auth/me")
            .then(response => setUser(response.data))
            .catch(error => {
                setUser(null)
                console.log("Not logged in:", error.response?.status)
            })
    }

    useEffect(() => {
        loadUser();
    }, [])

    const navigate = useNavigate()

    const handleLogout = () => {
        axios.post("/api/auth/logout")
            .then(() => {
                setUser(null)
                void navigate("/login")
            })
            .catch(error => {
                console.log("Logout failed:", error.response?.status)
            })
    }

    return (
        <Routes>
            <Route path="/login" element={<LoginPage/>}/>
            <Route element={<ProtectedRoute user={user}/>}>
                <Route path="/" element={<HomePage/>}/>
                <Route path="/plants" element={<PlantListPage/>}/>
                <Route path="/plants/new" element={<AddPlantPage/>}/>
                <Route path="/plants/:id" element={<PlantDetailsPage/>}/>
                <Route path="/plants/:id/edit" element={<EditPlantPage/>}/>
                <Route path="/profile" element={<ProfilePage onLogout={handleLogout}/>}/>
            </Route>
        </Routes>
    )
}

export default App
