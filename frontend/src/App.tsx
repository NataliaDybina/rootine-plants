import './App.css'
import {Route, Routes} from 'react-router'
import HomePage from './pages/HomePage'
import LoginPage from './pages/LoginPage'
import axios from 'axios'
import {useEffect} from "react";

function App() {
    const loadUser = () => {
        axios.get("/api/auth/me")
            .then(response => console.log(response.data))
            .catch(error => console.log("Not logged in:", error.response?.status))
    }

    useEffect(() => {
        loadUser();
    }, [])

    return (
        <Routes>
            <Route path="/" element={<HomePage/>}/>
            <Route path="/login" element={<LoginPage/>}/>
        </Routes>
    )
}

export default App
