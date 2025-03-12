package ece651.FactorySimulator.Requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;

import java.util.Objects;

public class Request {
    @JsonProperty("RequestUID")
    protected int uid; // Unique Request id
    @JsonProperty("creatTime")
    protected int createTime;
    @JsonProperty("type")
    protected String type;
    @JsonProperty("source")
    protected String sourceFactory;
    @JsonProperty("target")
    protected String targetFactory;
    @JsonProperty("status")
    protected RequestStatus status = RequestStatus.PENDING;


    public Request() {
    }

    public Request(String type, String source, String target) {
        this.uid = UidGenerator.getInstance().getUid();
        this.createTime = SequenceStepper.getInstance().getTimeStamp();
        this.type = type;
        this.sourceFactory = source;
        this.targetFactory = target;
    }

    public int getUid() {
        return uid;
    }

    public String getSourceFactory() {
        return sourceFactory;
    }

    public String getTargetFactory() {
        return targetFactory;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public String getType() {
        return type;
    }

    public int getCreateTime() {
        return createTime;
    }

    @Override
    public String toString() {
        return "[Request " +
                "uid=" + uid +
                "]: createTime=" + createTime +
                ", type='" + type + '\'' +
                ", sourceFactory='" + sourceFactory + '\'' +
                ", targetFactory='" + targetFactory + '\'' +
                ", state=" + status;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Request request = (Request) o;
        return uid == request.uid && createTime == request.createTime && Objects.equals(type, request.type) && Objects.equals(sourceFactory, request.sourceFactory) && Objects.equals(targetFactory, request.targetFactory) && status == request.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(uid, createTime, type, sourceFactory, targetFactory, status);
    }
}
