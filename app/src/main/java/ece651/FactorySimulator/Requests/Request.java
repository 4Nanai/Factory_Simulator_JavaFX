package ece651.FactorySimulator.Requests;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;

import java.util.Objects;

public class Request {
    @JsonProperty("RequestUID")
    protected int uid; // Unique Request id
    @JsonProperty("creatTime")
    protected int createTime;
    @JsonProperty("recipe")
    protected String recipe; // Aka Recipe's output
    @JsonProperty("source")
    protected String sourceFactory;
    @JsonProperty("target")
    protected String targetFactory;
    @JsonProperty("status")
    protected RequestStatus status = RequestStatus.PENDING;
    @JsonProperty("latency")
    protected int latency = 0;


    public Request() {
    }

    public Request(String recipe, String source, String target, int latency) {
        this.uid = UidGenerator.getInstance().getUid();
        this.createTime = SequenceStepper.getInstance().getTimeStamp();
        this.recipe = recipe;
        this.sourceFactory = source;
        this.targetFactory = target;
        this.latency = latency;
    }

    public int getUid() {
        return uid;
    }

    @JsonGetter("source")
    public String getSourceFactoryName() {
        return sourceFactory;
    }
    @JsonGetter("target")
    public String getTargetFactoryName() {
        return targetFactory;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    @JsonGetter("recipe")
    public String getRecipeName() {
        return recipe;
    }

    public int getCreateTime() {
        return createTime;
    }

    /**
     * Buildings call this method to work on request
     * @return The latency required for production
     */
    public int processRequest() {
        return --latency;
    }

    @Override
    public String toString() {
        return "[Request " +
                "uid=" + uid +
                "]: createTime=" + createTime +
                ", recipe='" + recipe + '\'' +
                ", sourceFactory='" + sourceFactory + '\'' +
                ", targetFactory='" + targetFactory + '\'' +
                ", state=" + status;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Request request = (Request) o;
        return uid == request.uid && createTime == request.createTime && latency == request.latency && Objects.equals(recipe, request.recipe) && Objects.equals(sourceFactory, request.sourceFactory) && Objects.equals(targetFactory, request.targetFactory) && status == request.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(uid, createTime, recipe, sourceFactory, targetFactory, status, latency);
    }
}
