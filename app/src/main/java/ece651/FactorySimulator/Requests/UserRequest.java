package ece651.FactorySimulator.Requests;

public class UserRequest extends Request{
    public UserRequest(String type, String target) {
        super(type, null, target);
    }

    public UserRequest(Request request) {
        this.uid = request.uid;
        this.createTime = request.createTime;
        this.type = request.type;
        this.sourceFactory = request.sourceFactory;
        this.targetFactory = request.targetFactory;
        this.status = request.status;
    }

    @Override
    public String getSourceFactory() {
        return null;
    }
}
