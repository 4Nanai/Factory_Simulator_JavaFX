package ece651.FactorySimulator.Requests;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.Objects;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.DEDUCTION,
        defaultImpl = Request.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = UserRequest.class),
        @JsonSubTypes.Type(value = RecipeWrappedRequest.class),
        @JsonSubTypes.Type(value = BuildingConstructionRequest.class),
        @JsonSubTypes.Type(value = RouteConstructionRequest.class),
})
public class Request {
    @JsonProperty("uid")
    protected int uid; // Unique Request id
    @JsonProperty("create_time")
    protected int createTime;
    @JsonProperty("recipe")
    protected String recipe; // Aka Recipe's output
    /**
     * sourceFactory is the name of the factory that send the request
     */
    @JsonProperty("source")
    protected String sourceFactory;
    /**
     * targetFactory is the name of the factory that will receive the request
     */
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
        this.uid = data.getUidGenerator().getUid();
        this.createTime = data.getSequenceStepper().getTimestamp();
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
     * Get the number of ingredients needed for this request
     * @return number of ingredients needed
     */
    public int getLatency() {
        return latency;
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

    public String showInfo() {
        return recipe + "(" + targetFactory + " -> " + sourceFactory + ")";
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
