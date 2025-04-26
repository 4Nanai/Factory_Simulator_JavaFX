package ece651.FactorySimulator.Networking;

public interface SessionedResponseCallback<T> extends ResponseCallback<T> {
    void onInvalidSession();
}
