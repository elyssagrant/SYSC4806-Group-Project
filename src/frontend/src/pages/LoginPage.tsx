import { useState } from "react";



export default function LoginPage() {


    const [doRegister, setDoRegister] =  useState(false);


    return (
        <div className="formNameContainer">
            { 
            doRegister ? 
                (
                    <div>
                        <form>
                            <label htmlFor="username">First name:</label>
                            <input type="text" id="username" name="fname"></input>
                            <label htmlFor="password">Last name:</label>
                            <input type="text" id="password" name="password"></input>
                            <label htmlFor="machingPassword">Last name:</label>
                            <input type="text" id="password" name="machingPassword"></input>
                        </form>
                    </div>
                ) : 
                (
                    <div>
                        <form>
                            <label htmlFor="username">First name:</label>
                            <input type="text" id="username" name="fname"></input>
                            <label htmlFor="password">Last name:</label>
                            <input type="text" id="password" name="password"></input>
                        </form>
                    </div>
                )
            }
    </div>)


}