package com.dearlavion.storeengine.survey;

import com.dearlavion.storeengine.survey.request.SurveyAnswersRequest;
import com.dearlavion.storeengine.survey.response.ExplainResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * "Try a trip" for admins. A POST because the answers are a body, but it changes nothing, so
 * SecurityConfig gates it with the {@code BASIC_READ} permission rather than {@code BASIC_UPDATE}.
 */
@RestController
@RequestMapping("/admin/survey")
@RequiredArgsConstructor
public class AdminSurveyController {

    private final SurveyService service;

    @PostMapping("/explain")
    public ExplainResponse explain(@Valid @RequestBody SurveyAnswersRequest answers) {
        return service.explain(answers);
    }
}
