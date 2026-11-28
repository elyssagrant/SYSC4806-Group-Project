package sysc4806.project.FeatureToggling;

import org.ff4j.aop.Flip;
import org.springframework.stereotype.Component;

public interface NumberRangeToggle {
    @Flip(name = "numberRange", alterBean = "numberRangeFloat")
    boolean doFloats();
}

@Component("numberRange")
class IntegerNumberRange implements NumberRangeToggle {
    public boolean doFloats() { return false; }
}
@Component("numberRangeFloat")
class FloatNumberRange implements NumberRangeToggle {
    public boolean doFloats() { return true;  }
}