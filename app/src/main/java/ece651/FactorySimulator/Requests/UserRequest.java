package ece651.FactorySimulator.Requests;

public class UserRequest extends Request{
    public UserRequest(String recipe, String target, int latency) {
        super(recipe, null, target, latency);
    }

    public UserRequest(Request request) {
        this.uid = request.uid;
        this.createTime = request.createTime;
        this.recipe = request.recipe;
        this.sourceFactory = request.sourceFactory;
        this.targetFactory = request.targetFactory;
        this.status = request.status;
        this.latency = request.latency;
    }

    @Override
    public String getSourceFactoryName() {
        return null;
    }
}
