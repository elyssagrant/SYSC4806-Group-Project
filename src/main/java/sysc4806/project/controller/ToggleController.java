package sysc4806.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.ff4j.FF4j;

@Controller
@RequestMapping("/toggle")
public class ToggleController {
    @Autowired
    private final FF4j ff4j;

    public ToggleController(FF4j ff4j) {
        this.ff4j = ff4j;
    }

    public record ToggleStates(boolean multipleChoice, boolean numberRange, boolean barChart) {}

    @PostMapping("/multipleChoice")
    public ResponseEntity<Boolean> toggleMultipleChoice() {
        if (ff4j.getFeature("multipleChoice").isEnable()) {
            ff4j.disable("multipleChoice");
        } else {
            ff4j.enable("multipleChoice");
        }

        if (ff4j.getFeature("multipleChoice").isEnable()) {
            return ResponseEntity.accepted().body(true);
        }
        return ResponseEntity.accepted().body(false);
    }

    @PostMapping("/numberRange")
    public ResponseEntity<Boolean> toggleNumberRange() {
        if (ff4j.getFeature("numberRange").isEnable()) {
            ff4j.disable("numberRange");
        } else {
            ff4j.enable("numberRange");
        }

        if (ff4j.getFeature("numberRange").isEnable()) {
            return ResponseEntity.accepted().body(true);
        }
        return ResponseEntity.accepted().body(false);
    }

    @PostMapping("/barchart")
    public ResponseEntity<Boolean> toggleBarChart() {
        if (ff4j.getFeature("multipleChoiceChart").isEnable()) {
            ff4j.disable("multipleChoiceChart");
        } else {
            ff4j.enable("multipleChoiceChart");
        }

        if (ff4j.getFeature("multipleChoiceChart").isEnable()) {
            return ResponseEntity.accepted().body(true);
        }
        return ResponseEntity.accepted().body(false);
    }

    @GetMapping
    public ResponseEntity<ToggleStates> toggleChart() {
        ToggleStates body = new ToggleStates(
                ff4j.getFeature("multipleChoice").isEnable(),
                ff4j.getFeature("numberRange").isEnable(),
                ff4j.getFeature("multipleChoiceChart").isEnable()
        );
        return ResponseEntity.ok(body);
    }
}
