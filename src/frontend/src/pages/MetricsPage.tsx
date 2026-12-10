import { useEffect, useState } from "react";
import * as ep from "../metricsEndpoints";
import {Result, OwnedSurveySummary} from "../types";
import DiscoveryTable from "../otherComponents/DiscoveryTable";

const PAGE_SIZE = 10;

export default function Metrics() {
    const [id, setId] = useState("");
    const [confirmId, setConfirmId] = useState(false);
    const [fetchError, setFetchError] = useState(false);
    const [errorMessage, setErrorMessage] = useState("");
    const [results, setResults] = useState<Result[]>([]);

    useEffect(()=> {
        let metricsId = localStorage.getItem("metrics-id");
        if (metricsId !== null && metricsId !== undefined && metricsId !== "") {
            setId(metricsId);
            localStorage.setItem("metrics-id", "");
        }
    }, [])

    async function isViewable() : Promise<boolean> {
        try {
            const ownedSurveys: OwnedSurveySummary[] = await ep.getOwnedSurveys();

            let owned : boolean = false;

            for(let i = 0; i < ownedSurveys.length; i++) {
                if(ep.getSurveyId(ownedSurveys[i]).toString() == id) {
                    owned = true
                    if(ep.isSurveyOpen(ownedSurveys[i])) {
                        setErrorMessage("Cannot view metrics: Form must be closed before metrics can be view");
                        return false;
                    }
                }
            }

            if(!owned) {
                setErrorMessage("Cannot view metrics: You are not the owner of this survey")
                return false;
            }

            return true;

        } catch (err : any)
        {
            setErrorMessage("Cannot view metrics: " + err.message);
            return false;
        }



        if(!owned) {
            setErrorMessage("Cannot view metrics: You are not the owner of this survey")
            return false;
        }

        return true;
    }
    async function generateMetrics() {
        try {

            if(!await isViewable()) {
                setFetchError(true);
                return;
            }

            const metrics: Result[] = await ep.getMetrics(id);

            setResults(metrics);
            setFetchError(false);
            setErrorMessage("");

        } catch (err: any) {
            setErrorMessage(
                "There was an error retrieving the metrics: " + err.message
            );
            setFetchError(true);
            return;
        }

        setConfirmId(true);
    }

    // function resetMetrics() {
    //     setResults([]);
    //     setErrorMessage("");
    //     setConfirmId(false);
    //     setFetchError(false);
    //     setId("");
    // }

    return (
        <div className="allResultsContainer">
            {confirmId ? (
                <>
                <div className="metricsTitle">
                    Metrics for survey id # {id}
                </div>
                    {results.map((r, i) => (
                        <div className="singleResultContainer">

                        <div className="metricsSubTitle">
                            Results for Question id# {ep.getId(r)}
                        </div>

                            {(ep.isMultipleChoice(r) || ep.isNumberRange(r)) ? (
                                <img
                                    src={`data:image/png;base64,${ep.getChart(r)}`}
                                    alt={`Chart for question ${i + 1} PNG`}
                                    className="metricsChart"
                                />

                            ) : ep.isText(r) ? (
                                <div>
                                <div className="metricsSubTitle">
                                    Question: "{ep.getQuestionText(r)}"
                                </div>

                                {ep.getTextResponses(r).map((text, i) => (
                                    <div className="textResponseBoby">
                                        {text}
                                    </div>
                                ))}
                                </div>
                            ) : null}

                        </div>
                    ))}
                </>
            ) : (
                <div className="formNameContainer">
                    <h1>View Survey Metrics</h1>
                    <DiscoveryTable showOwned={true} pageSize={PAGE_SIZE} onRowClick={() => {}} loadFlag={0}></DiscoveryTable>
                    <p className="questionNumber">Please enter an id.</p>
                    <label>
                        ID
                        <input
                            type="text"
                            value={id}
                            placeholder={id}
                            onChange={(e) => setId(e.target.value)}
                        />
                    </label>
                    <button className="button" onClick={generateMetrics}>Show Metrics</button>
                    {fetchError && <p className="errorText">${errorMessage}</p>}
                </div>
            )
            }
        </div>
    );
}