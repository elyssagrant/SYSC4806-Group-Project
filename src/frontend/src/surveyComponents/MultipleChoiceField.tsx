import { MultipleChoiceQuestion } from '../types';
import { useEffect, useId } from 'react'
import { FieldProps } from './componentTypes';


export default function MultipleChoiceField( props: FieldProps<MultipleChoiceQuestion>) {
    const { question } = props;
    const groupName = useId();


    if (props.mode === 'edit') {
        const { onChange } = props;

        const updateChoice = (index: number, text: string) => {
            onChange({...question, choices: question.choices.map((choice, i) => (i === index ? text : choice))});
        }

        const addChoice = () =>  {
            onChange({...question, choices: [...question.choices, ""]})
        }

        const removeChoice = (index: number) =>  {
            onChange({ ...question, choices: question.choices.filter((_, i) => i !== index) })
        }

        return (
            <div className="formField">
                <label className="questionInput">
                    <input
                        type="text"
                        value={question.questionText}
                        placeholder="Question goes here"
                        onChange={e => onChange({ ...question, questionText: e.target.value })}
                    />
                    {
                        question.choices.map((choice, i) => (
                            <div>
                                <label className="multipleChoiceOption">
                                    <input
                                        type="text"
                                        value={choice}
                                        placeholder={`Option ${i + 1}`}
                                        onChange={(e) => updateChoice(i, e.target.value)}
                                    />
                                    <button type="button" onClick={(() => removeChoice(i))}>Remove</button>
                                </label>
                            </div>
                        ))
                    }
                    <button type="button" onClick={(() => addChoice())}>Add Choice</button>
                </label>

            </div>
        )

    } else {
        const { value, onAnswer } = props;
        const selected = Array.isArray(value) ? (value as string[]) : [];

        const toggleChoice = (choice: string) => {
            onAnswer(selected.includes(choice)
                ? selected.filter(c => c !== choice)
                : [...selected, choice]);
        };

        return (
            <div className="formField">
                <p className="questionLabel">{question.questionText}</p>
                { question.choices.map((choice, i) => (
                    <div>
                        <label className="multipleChoiceOption">
                            <input
                                type={question.toggle ? "checkbox" : "radio"}
                                name={groupName}
                                value={choice}
                                checked={selected.includes(choice)}
                                onChange={() => question.toggle ? toggleChoice(choice) : onAnswer([choice])}
                            />
                            {choice}
                        </label>
                    </div>
                ))
                    
                }
            </div>
        )

    }
}