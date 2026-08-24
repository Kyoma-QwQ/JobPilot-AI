package com.ruan.jobagent.dto.interview;

import java.util.List;

public class AnswerEvaluationResult {

    private int score;
    private String level;
    private String comment;
    private List<String> suggestions;
    private String referenceAnswer;
    private boolean shouldAddToWrongBook;

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(List<String> suggestions) {
        this.suggestions = suggestions;
    }

    public String getReferenceAnswer() {
        return referenceAnswer;
    }

    public void setReferenceAnswer(String referenceAnswer) {
        this.referenceAnswer = referenceAnswer;
    }

    public boolean isShouldAddToWrongBook() {
        return shouldAddToWrongBook;
    }

    public void setShouldAddToWrongBook(boolean shouldAddToWrongBook) {
        this.shouldAddToWrongBook = shouldAddToWrongBook;
    }
}
