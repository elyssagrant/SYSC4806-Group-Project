import { useEffect, useState } from "react";
import { OwnedSurveySummary, SurveySummary } from '../types';
import { getOwnedSurveys, getSurveys } from "../formEndpoints";
interface DiscoveryTableProps {
    showOwned: boolean
    onRowClick: (summary: SurveySummary | OwnedSurveySummary) => void
    pageSize: number
    loadFlag: number
}

/**
 * A table that displays all available forms, paginated
 */
export default function DiscoveryTable(props: DiscoveryTableProps) {
    const { pageSize, showOwned, onRowClick, loadFlag} = props;
    const [pageNum, setPageNum] = useState(0);
    const [data, setData] = useState<OwnedSurveySummary[] | SurveySummary[]>([])

    let tableHeaders: string[] = [];
    if (showOwned) {
        tableHeaders = ["ID", "Title", "Questions", "Responses", "Created", "Open"];
    } else {
        tableHeaders = ["ID", "Title", "Author", "Questions", "Responses", "Created"];
    }

    useEffect(() => {
        tableLoad();
    // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [loadFlag]);

    async function tableLoad () {
        if (showOwned) {
            setData(await getOwnedSurveys(0, pageSize));
        } else {
            setData(await getSurveys(0, pageSize));
        }
    }

    async function onPageChange(pageNum: number) {
        setPageNum(pageNum);
        if (showOwned) {
            setData(await getOwnedSurveys(pageNum, pageSize));
        } else {
            setData(await getSurveys(pageNum, pageSize));
        }
    }

    return (
        <> 
        {(data.length !== 0 || pageNum !== 0) && (
        <div className="survey-table-div">
            <table className="survey-table">
                <thead>
                    {
                        tableHeaders.map((header) => (
                            <th>{header}</th>
                        ))
                    }
                </thead>
                <tbody>
                    {data.map((SurveySummary) => (
                        <tr key={SurveySummary.id}>
                        {(Object.keys(SurveySummary) as (keyof typeof SurveySummary)[]).map((key) => (
                            <td key={key} onClick={() => onRowClick(SurveySummary)}>
                                {typeof SurveySummary[key] === 'object' 
                                && SurveySummary[key] instanceof Date
                                ? (SurveySummary[key] as Date).toLocaleDateString()
                                : (SurveySummary[key] as string | number)}
                            </td>
                        ))}
                        </tr>
                    ))}
                </tbody>
            </table>
            <div className="pageButtonDiv">
                <button className="pageButton" onClick={() => onPageChange(Math.max(pageNum - 1, 0))}>{"<<"}</button>
                <p>Page {pageNum + 1}</p>
                <button className="pageButton" onClick={() => onPageChange(Math.max(pageNum + 1, 0))}>{">>"}</button>
            </div>
        </div>
        )}
        </>
    );
}