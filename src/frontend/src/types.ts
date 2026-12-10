import MultipleChoiceField from './surveyComponents/MultipleChoiceField';
import TextField from './surveyComponents/TextField';
import NumberRangeField from './surveyComponents/NumberRangeField';
/**
 * This files contains a bunch of types that are used by the frontend to render and send form information
 * These types mimic the schema.txt I wrote and should be casted back and forth
 * *On making a new question type, it should also be added here.
 */

export interface TextQuestion {
    type: 'Text'
    id: number
    questionText: string
    toggle: boolean
}

export interface NumberRangeQuestion {
    type: 'NumberRange'
    id: number
    questionText: string
    lowerBound: number
    upperBound: number
    toggle: boolean

}

export interface MultipleChoiceQuestion {
    type: 'MultipleChoice'
    id: number
    questionText: string
    choices: string[]
    toggle: boolean

}

export type Question = MultipleChoiceQuestion | NumberRangeQuestion | TextQuestion;

export interface Form {
    name: string
    version: number
    questions: Question[]
}

export interface Result {
    questionId: number;
    type: string;
    questionText: string;
    chart: string;
    textResponses: string[];
}

export interface Answer {
    id: number
    type: string
    response: number | string | string[] | number[]
}

export interface SurveySummary {
    id: number
    title: string
    author: string
    numberOfQuestions: number
    numberOfResponses: number
    dateCreated: Date
}

export interface OwnedSurveySummary {
    id: number
    title: string
    numberOfResponses: number
    numberOfQuestions: number
    dateCreated: Date
    open: string
}