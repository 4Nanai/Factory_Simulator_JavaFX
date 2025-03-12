package ece651.FactorySimulator.Requests;

public class UserRequest extends Request{
    public UserRequest(String type, String target) {
        super(type, null, target);
    }

    @Override
    public String getSourceFactory() {
        return null;
    }
}
