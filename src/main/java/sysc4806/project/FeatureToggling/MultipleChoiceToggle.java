package sysc4806.project.FeatureToggling;

import org.ff4j.aop.Flip;
import org.springframework.stereotype.Component;

public interface MultipleChoiceToggle {

    @Flip(name = "multipleChoice", alterBean = "multipleSelectChoice")
    boolean doMultipleSelection();
}

@Component("multipleChoice")
class SingleSelectMultipleChoice implements MultipleChoiceToggle {
    @Override
    public boolean doMultipleSelection() {return false;}
}

@Component("multipleSelectChoice")
class MultiSelectMultipleChoice implements MultipleChoiceToggle {
    @Override
    public boolean doMultipleSelection() {return true;}
}
