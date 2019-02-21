
package com.mnasat.nashmi.courier.repo.remote.retrofit.dto.faq;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.thoughtbot.expandablerecyclerview.models.ExpandableGroup;

import java.io.Serializable;
import java.util.List;

public class Response extends ExpandableGroup<Question> implements Serializable
{

    @SerializedName("question")
    @Expose
    private Question question;
    private final static long serialVersionUID = -1150332956123353975L;

    public Response(String title, List<Question> items) {
        super(title, items);
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

}
