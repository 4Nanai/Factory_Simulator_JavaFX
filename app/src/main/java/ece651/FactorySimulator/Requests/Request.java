package ece651.FactorySimulator.Requests;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.Objects;

public class Request {
    @JsonProperty("RequestUID")
    protected int uid; // Unique Request id
    @JsonProperty("createTime")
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

    /**
     * Constructor for Request using FactorySimulationData
     * @param recipe name of the recipe
     * @param source name of the source factory
     * @param target name of the target factory
     * @param latency latency required for production
     * @param data FactorySimulationData object to get UID and timestamp
     */
    public Request(String recipe, String source, String target, int latency, FactorySimulationData data) {
        this(recipe, source, target, latency, data.getUidGenerator().getUid(), data.getSequenceStepper().getTimestamp());
    }

    /**
     * Constructor for Request using parameters
     * @param recipe name of the recipe
     * @param source name of the source factory
     * @param target name of the target factory
     * @param latency latency required for production
     * @param uid unique request id
     * @param createTime timestamp of request creation
     */
    public Request(String recipe, String source, String target, int latency, int uid, int createTime) {
        this.uid = uid;
        this.createTime = createTime;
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
     */
    public void processRequest() {
        this.latency--;
        if (this.latency == 0) {
            status = RequestStatus.COMPLETED;
        }
    }

    @Override
    public String toString() {
        return "Request " + uid + " : " + status + " (Created at " + createTime + ")";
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
