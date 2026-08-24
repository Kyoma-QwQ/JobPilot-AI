package com.ruan.jobagent.dto.questionbank;

import java.util.ArrayList;
import java.util.List;

public class QuestionTextImportResult {

    private List<PersonalQuestionDraft> questions = new ArrayList<>();

    public List<PersonalQuestionDraft> getQuestions() {
        return questions;
    }

    public void setQuestions(List<PersonalQuestionDraft> questions) {
        this.questions = questions == null ? new ArrayList<>() : questions;
    }
}
