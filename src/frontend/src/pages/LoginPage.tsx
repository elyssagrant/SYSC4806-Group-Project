
import { FormEvent, useState } from "react"
import { useNavigate } from "react-router-dom";
import Wave from 'react-wavify'

export interface LoginPageProps {

}

export default function LoginPage(props: LoginPageProps) {
    const [doRegister, setDoRegister] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const navigate = useNavigate();

    function postForm(url: string, data: Record<string,string>) {
        return fetch(url, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: new URLSearchParams(data),
        credentials: "same-origin",
        });
    }

    async function handleSubmit(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        setError(null);
        const formData = new FormData(e.currentTarget);
        const username = String(formData.get("username"));
        const password = String(formData.get("password"));

        if (doRegister) {
            if (password !== formData.get("matching-password")) {
                setError("Passwords don't match");
                return;
            }
            const response = await postForm("/user/register", { username, password });
            if (response.status != 200  || response.url.includes("error")) { 
                setError("Could not create account"); return; 
            }
        }

        const response = await postForm("/login", { username, password });
        if (response.status != 200  || response.url.includes("error")) {
            setError("Invalid username or password");
            return;
        }
        window.location.href = "/"; //send user back
    }

    return (
        <>
            <Wave className="backgroundwave"
                fill='cornflowerblue'
                paused={false}
                style={{ display: 'flex' }}
                options={{
                height: 300,
                amplitude: 50,
                speed: 0.15,
                points: 10
                }}
            />
        <div className="formNameContainer">
            <div>
                <h1>{doRegister ? "Register" : "Login"}</h1>
            <form className="singleQuestionContainer" onSubmit={handleSubmit}>
                <label htmlFor="username">Username</label><br/>
                <input type="text" id="username" name="username" maxLength={30} required /><br/>
                <label htmlFor="password">Password</label><br/>
                <input type="password" id="password" name="password" maxLength={30} required /><br/>
                {doRegister && (<>
                    <label htmlFor="matching-password">Confirm Password</label><br/>
                    <input type="password" id="matching-password" name="matching-password" required />
                </>)}
                {error && <p className="error">{error}</p>} <br></br>
                <input type="submit" value={doRegister ? "Create account" : "Log in"} />
                <button type="button" onClick={() => setDoRegister(!doRegister)}>
                {doRegister ? "Have an account? Log in" : "Need an account? Register"}
            </button>
            </form>
            </div>
        </div>
        </>
    )

}