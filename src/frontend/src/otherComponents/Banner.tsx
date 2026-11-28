import { NavLink } from 'react-router-dom';
import { getToggles, toggleQuestionTypes } from '../formEndpoints';
import { useEffect, useState } from 'react';

export default function Banner() {
    const [tgMultipleChoice, setTGMultipleChoice] = useState(localStorage.getItem("toggleMultipleChoice") === "true");
    const [tgBarChart, setTGBarChart] = useState(localStorage.getItem("toggleBarChart") === "true");
    const [tgNumberRange, setTGNumberRange] = useState(localStorage.getItem("toggleNumberRange") === "true");

    useEffect(() => {
        loadButtonStates().catch(() =>
            console.error("Could not load toggle states")
        );
    }, []);

    async function loadButtonStates () {
        const toggles = await getToggles()
        setTGMultipleChoice(toggles[0]);
        setTGNumberRange(toggles[1])
        setTGBarChart(toggles[2]);
    }

    async function toggleBarChart() {
        try {
            const currentState = await toggleQuestionTypes("BarChart");
            localStorage.setItem("toggleBarChart", String(currentState));
            setTGBarChart(currentState);
        } catch (error: any) {
            console.error("There was a problem toggling the chart type");
        } 

    }

    async function toggleMultipleChoice() {
        try {
            const currentState = await toggleQuestionTypes("MultipleChoice");
            localStorage.setItem("toggleMultipleChoice", String(currentState));
            setTGMultipleChoice(currentState);
        } catch (error: any) {
            console.error("There was a problem toggling multiple choice");
        } 
    }

    async function toggleNumberRange() {
        try {
            const currentState = await toggleQuestionTypes("NumberRange");
            localStorage.setItem("toggleNumberRange", String(currentState));
            setTGNumberRange(currentState);
        } catch (error: any) {
            console.error("There was a problem toggling number range");
        } 
    }

    return (
    <div className="topbar">
        <img className="banner-logo" alt="The logo of Waveform - a blue wave with an aqua-coloured title reading Waveform" src='/title-image.png'></img>
        <nav className="tabs">
            <NavLink className="tab" to="/">Home</NavLink>
            <NavLink className="tab" to="/createform">Create Form</NavLink>
            <NavLink className="tab" to="/viewform" >View Form</NavLink>
            <NavLink className="tab" to="/metrics" >Metrics</NavLink>
            <button className={tgBarChart ? "tab-toggle" : "tab"} onClick={toggleBarChart}>ToggleBarChart</button>
            <button className={tgMultipleChoice ? "tab-toggle" : "tab"} onClick={toggleMultipleChoice}>ToggleMultipleChoice</button>
            <button className={tgNumberRange ? "tab-toggle" : "tab"} onClick={toggleNumberRange}>ToggleNumberRange</button>
        </nav>
    </div>
    )
}