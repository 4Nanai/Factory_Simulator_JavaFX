package ece651.FactorySimulator.Networking;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ece651.FactorySimulator.Networking.DTOs.*;
import okhttp3.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NetworkClient {
    private static final MediaType JSON_CONTENT_TYPE = MediaType.parse("application/json; charset=utf-8");
    private static final Pattern BASE_URL_PATTERN = Pattern.compile("^(https?://)([a-zA-Z0-9\\-._~%]+)(:\\d{1,5})?(/)?$");

    private String baseURL;

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private String authToken;

    public NetworkClient(String baseURL) {
        this.baseURL = checkAndFormatBaseURL(baseURL);
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public void setBaseURL(String baseURL) {
        this.baseURL = checkAndFormatBaseURL(baseURL);
    }

    // ----------------- Helper Methods -----------------

    public static String checkAndFormatBaseURL(String url) {
        Matcher matcher = BASE_URL_PATTERN.matcher(url);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid base URL format");
        }
        if (url.endsWith("/")) {
            return url.substring(0, url.length() - 1);
        }
        return url;
    }

    private <T> void okHTTPRequest(String url, String method, Object requestBody, ResponseCallback<T> callback, JavaType responseType) {
        Request.Builder requestBuilder = new Request.Builder().url(url);

        // Attach token for any non-auth endpoints
        if (authToken != null && !url.contains("/api/auth/")) {
            requestBuilder.addHeader("X-Auth-Token", authToken);
        }

        // Set request method and body
        if ("GET".equalsIgnoreCase(method)) {
            requestBuilder.get();
        } else {
            RequestBody body = null;
            if (requestBody != null) {
                try {
                    body = RequestBody.create(objectMapper.writeValueAsString(requestBody), JSON_CONTENT_TYPE);
                } catch (JsonProcessingException e) {
                    callback.onError("Failed to serialize request body: " + e.getMessage());
                    return;
                }
            } else {
                body = RequestBody.create("", JSON_CONTENT_TYPE);
            }

            if ("POST".equalsIgnoreCase(method)) {
                requestBuilder.post(body);
            } else if ("PUT".equalsIgnoreCase(method)) {
                requestBuilder.put(body);
            } else if ("DELETE".equalsIgnoreCase(method)) {
                requestBuilder.delete(body);
            }
        }

        httpClient.newCall(requestBuilder.build()).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("Request failed: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try (ResponseBody responseBody = response.body()) {
                    if (!response.isSuccessful()) {
                        // Unauthorized for invalid session
                        if (response.code() == 401) {
                            authToken = null; // Clear saved auth token on invalid session
                            if (callback instanceof SessionedResponseCallback<T> sesCallback) {
                                sesCallback.onInvalidSession();
                            }
                        } else {
                            try {
                                JsonNode rootNode = objectMapper.readTree(responseBody.string());
                                if (rootNode.has("error")) {
                                    String errorMessage = rootNode.get("error").asText();
                                    callback.onError(errorMessage);
                                } else {
                                    callback.onError("Unexpected error: " + response.message());
                                }
                            } catch (JsonProcessingException e) {
                                callback.onError("Unexpected error: " + e.getMessage());
                            }
                        }
                        return;
                    }

                    if (responseBody == null) {
                        callback.onError("Empty response");
                        return;
                    }

                    String responseBodyString = responseBody.string();
                    handleResponse(responseBodyString, callback, responseType);
                }
            }
        });
    }

    private <T> void request(String url, String method, Object requestBody, ResponseCallback<T> callback, Class<T> responseType) {
        JavaType javaType = objectMapper.getTypeFactory().constructType(responseType);
        okHTTPRequest(url, method, requestBody, callback, javaType);
    }

    private <T> void request(String url, String method, Object requestBody, ResponseCallback<T> callback, JavaType javaType) {
        okHTTPRequest(url, method, requestBody, callback, javaType);
    }

    private <T> void handleResponse(String responseBody, ResponseCallback<T> callback, JavaType responseType) {
        try {
            JsonNode rootNode = objectMapper.readTree(responseBody);

            if (rootNode.has("success")) {
                boolean success = rootNode.get("success").asBoolean();

                if (success && rootNode.has("data")) {
                    T data = objectMapper.convertValue(rootNode.get("data"), responseType);
                    callback.onSuccess(data);
                } else if (!success && rootNode.has("error")) {
                    String errorMessage = rootNode.get("error").asText();
                    callback.onError(errorMessage);
                } else {
                    callback.onError("Unexpected response format: missing data field");
                }
            } else {
                callback.onError("Unexpected response format: missing success field");
            }
        } catch (Exception e) {
            callback.onError("Failed to parse response: " + e.getMessage());
        }
    }

    // Adaptor method from generic response to simulation response
    private void gameRequest(String url, String method, Object requestBody, SimulationResponseCallback callback) {
        request(url, method, requestBody, new SimulationResponseCallback() {
            @Override
            public void onSuccess(SimulationResponseDTO data) {
                callback.onSuccess(data);
            }

            @Override
            public void onInvalidSession() {
                authToken = null; // Clear saved auth token on invalid session
                callback.onInvalidSession();
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        }, SimulationResponseDTO.class);
    }

    // ----------------- Auth Methods -----------------

    public void register(UserRegistrationDTO registrationDTO, ResponseCallback<String> callback) {
        String url = baseURL + "/api/auth/register";
        request(url, "POST", registrationDTO, callback, String.class);
    }

    public void login(UserLoginDTO loginDTO, final ResponseCallback<String> callback) {
        String url = baseURL + "/api/auth/login";

        request(url, "POST", loginDTO, new ResponseCallback<Map<String, Object>>() {
            @Override
            public void onSuccess(Map<String, Object> data) {
                // Extract and store session token from the response
                try {
                    String username = (String) data.get("username");
                    if (username == null || username.isEmpty()) {
                        throw new IllegalArgumentException("Missing username");
                    }
                    String token = (String) data.get("session");
                    if (token == null || token.isEmpty()) {
                        throw new IllegalArgumentException("Missing token");
                    }
                    authToken = token; // Store the token for future requests
                    callback.onSuccess(username);
                } catch (Exception e) {
                    callback.onError("Login error: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        }, objectMapper.getTypeFactory().constructMapType(Map.class, String.class, Object.class));
    }

    public void logout(final ResponseCallback<String> callback) {
        String url = baseURL + "/api/auth/logout";

        request(url, "POST", null, new ResponseCallback<String>() {
            @Override
            public void onSuccess(String data) {
                authToken = null; // Clear auth token on logout
                callback.onSuccess(data);
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        }, String.class);
    }

    // ----------------- Game Progress Methods -----------------
    public void getInitJsonNames(SessionedResponseCallback<List<String>> callback) {
        String url = baseURL + "/api/prog/init_jsons";
        request(url, "GET", null, callback,
                objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
    }

    public void getGameProgresses(SessionedResponseCallback<List<GameProgressSummaryDTO>> callback) {
        String url = baseURL + "/api/prog";
        request(url, "GET", null, callback,
                objectMapper.getTypeFactory().constructCollectionType(List.class, GameProgressSummaryDTO.class));
    }

    public void createGameProgress(GameProgressCreateDTO createDTO, SessionedResponseCallback<GameProgressSummaryDTO> callback) {
        String url = baseURL + "/api/prog";
        request(url, "POST", createDTO, callback, GameProgressSummaryDTO.class);
    }

    public void deleteGameProgress(String name, SessionedResponseCallback<String> callback) {
        String url = baseURL + "/api/prog?name=" + name;
        request(url, "DELETE", null, callback, String.class);
    }

    public void getGameProgressIDByName(String name, SessionedResponseCallback<Long> callback) {
        String url = baseURL + "/api/prog/id?name=" + name;
        request(url, "GET", null, callback, Long.class);
    }

    // ----------------- Game Session Methods -----------------

    public void getCurrentState(long progressId, SimulationResponseCallback callback) {
        String url = baseURL + "/api/ses/" + progressId;
        gameRequest(url, "GET", null, callback);
    }

    public void build(long progressId, BuildDTO buildDTO, SimulationResponseCallback callback) {
        String url = baseURL + "/api/ses/" + progressId + "/build";
        gameRequest(url, "POST", buildDTO, callback);
    }

    public void step(long progressId, StepDTO stepDTO, SimulationResponseCallback callback) {
        String url = baseURL + "/api/ses/" + progressId + "/step";
        gameRequest(url, "POST", stepDTO, callback);
    }

    public void route(long progressId, RoutingDTO routingDTO, SimulationResponseCallback callback) {
        String url = baseURL + "/api/ses/" + progressId + "/route";
        gameRequest(url, "POST", routingDTO, callback);
    }

    public void request(long progressId, RequestDTO requestDTO, SimulationResponseCallback callback) {
        String url = baseURL + "/api/ses/" + progressId + "/request";
        gameRequest(url, "POST", requestDTO, callback);
    }

    public void rename(long progressId, RenameDTO renameDTO, SimulationResponseCallback callback) {
        String url = baseURL + "/api/ses/" + progressId + "/rename";
        gameRequest(url, "POST", renameDTO, callback);
    }

    public void setBuildingPolicy(long progressId, BuildingPolicyDTO policyDTO, SimulationResponseCallback callback) {
        String url = baseURL + "/api/ses/" + progressId + "/policy";
        gameRequest(url, "POST", policyDTO, callback);
    }

    public void setGlobalConfig(long progressId, GlobalConfigDTO configDTO, SimulationResponseCallback callback) {
        String url = baseURL + "/api/ses/" + progressId + "/global_config";
        gameRequest(url, "POST", configDTO, callback);
    }

    public void finish(long progressId, SimulationResponseCallback callback) {
        String url = baseURL + "/api/ses/" + progressId + "/finish";
        gameRequest(url, "POST", null, callback);
    }

    public void exit(long progressId, SimulationResponseCallback callback) {
        String url = baseURL + "/api/ses/" + progressId + "/exit";
        gameRequest(url, "POST", null, callback);
    }
}
