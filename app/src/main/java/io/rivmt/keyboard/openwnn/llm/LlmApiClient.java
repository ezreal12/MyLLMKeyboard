package io.rivmt.keyboard.openwnn.llm;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * LLM 서버와 통신하기 위한 API 클라이언트
 */
public class LlmApiClient {
    private static final String TAG = "LlmApiClient";
    private static final String BASE_URL = "https://api.arliai.com/v1";
    private static final String DEFAULT_MODEL = "Mistral-Nemo-12B-Instruct-2407";

    // 싱글톤 인스턴스
    private static LlmApiClient instance;
    
    // API 키
    private String apiKey;
    
    // 기본 모델
    private String defaultModel;
    
    // 스레드 풀
    private final ExecutorService executor;
    
    // 메인 스레드 핸들러
    private final Handler mainHandler;
    
    // 이벤트 리스너
    private final List<LlmResponseListener> listeners = new ArrayList<>();
    
    // 로그 리스너
    private final List<LlmLogListener> logListeners = new ArrayList<>();
    
    /**
     * 싱글톤 인스턴스 가져오기
     */
    public static synchronized LlmApiClient getInstance(Context context) {
        if (instance == null) {
            instance = new LlmApiClient(context);
        }
        return instance;
    }
    
    /**
     * 생성자
     */
    private LlmApiClient(Context context) {
        this.executor = Executors.newCachedThreadPool();
        this.mainHandler = new Handler(Looper.getMainLooper());
        
        // 설정에서 API 키 및 기본 모델 로드
        loadSettings(context);
    }
    
    /**
     * 설정에서 API 키 및 기본 모델 로드
     */
    public void loadSettings(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        this.apiKey = prefs.getString("llm_api_key", "");
        this.defaultModel = prefs.getString("llm_default_model", DEFAULT_MODEL);
        
        logDebug("설정 로드됨. 모델: " + defaultModel);
    }
    
    /**
     * API 키 설정
     */
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }
    
    /**
     * 기본 모델 설정
     */
    public void setDefaultModel(String model) {
        this.defaultModel = model;
    }
    
    /**
     * 응답 리스너 추가
     */
    public void addResponseListener(LlmResponseListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }
    
    /**
     * 응답 리스너 제거
     */
    public void removeResponseListener(LlmResponseListener listener) {
        listeners.remove(listener);
    }
    
    /**
     * 로그 리스너 추가
     */
    public void addLogListener(LlmLogListener listener) {
        if (!logListeners.contains(listener)) {
            logListeners.add(listener);
        }
    }
    
    /**
     * 로그 리스너 제거
     */
    public void removeLogListener(LlmLogListener listener) {
        logListeners.remove(listener);
    }
    
    /**
     * 디버그 로그 전송
     */
    private void logDebug(String message) {
        Log.d(TAG, message);
        for (LlmLogListener listener : logListeners) {
            mainHandler.post(() -> listener.onLogMessage(LogLevel.DEBUG, message));
        }
    }
    
    /**
     * 에러 로그 전송
     */
    private void logError(String message, Throwable e) {
        Log.e(TAG, message, e);
        for (LlmLogListener listener : logListeners) {
            mainHandler.post(() -> listener.onLogMessage(LogLevel.ERROR, message + ": " + e.getMessage()));
        }
    }
    
    /**
     * 모델 목록 가져오기
     */
    public void getAvailableModels(final ModelListCallback callback) {
        if (apiKey.isEmpty()) {
            logError("API 키가 설정되지 않았습니다", new IllegalStateException("API 키 없음"));
            mainHandler.post(() -> callback.onFailure("API 키가 설정되지 않았습니다"));
            return;
        }
        
        executor.execute(() -> {
            try {
                URL url = new URL(BASE_URL + "/models");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Authorization", "Bearer " + apiKey);
                
                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    
                    // JSON 파싱하여 모델 목록 추출
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray modelsArray = jsonResponse.getJSONArray("data");
                    List<String> models = new ArrayList<>();
                    
                    for (int i = 0; i < modelsArray.length(); i++) {
                        JSONObject modelObj = modelsArray.getJSONObject(i);
                        models.add(modelObj.getString("id"));
                    }
                    
                    logDebug("모델 목록 가져옴: " + models.size() + "개");
                    final List<String> finalModels = models;
                    mainHandler.post(() -> callback.onSuccess(finalModels));
                } else {
                    BufferedReader errorReader = new BufferedReader(
                            new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8));
                    StringBuilder errorResponse = new StringBuilder();
                    String line;
                    while ((line = errorReader.readLine()) != null) {
                        errorResponse.append(line);
                    }
                    errorReader.close();
                    
                    String errorMessage = "모델 목록 가져오기 실패: " + responseCode + " " + errorResponse.toString();
                    logError(errorMessage, new IOException(errorMessage));
                    final String finalErrorMessage = errorMessage;
                    mainHandler.post(() -> callback.onFailure(finalErrorMessage));
                }
                
                connection.disconnect();
            } catch (Exception e) {
                String errorMessage = "모델 목록 가져오기 중 오류 발생";
                logError(errorMessage, e);
                mainHandler.post(() -> callback.onFailure(errorMessage + ": " + e.getMessage()));
            }
        });
    }
    
    /**
     * 텍스트 토큰화
     */
    public void tokenizeText(String text, String model, final TokenizeCallback callback) {
        if (apiKey.isEmpty()) {
            logError("API 키가 설정되지 않았습니다", new IllegalStateException("API 키 없음"));
            mainHandler.post(() -> callback.onFailure("API 키가 설정되지 않았습니다"));
            return;
        }
        
        executor.execute(() -> {
            try {
                URL url = new URL(BASE_URL + "/tokenize");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Authorization", "Bearer " + apiKey);
                connection.setDoOutput(true);
                
                // 요청 본문 준비
                JSONObject requestBody = new JSONObject();
                requestBody.put("model", model != null ? model : defaultModel);
                
                // 메시지 포맷 구성
                JSONArray messages = new JSONArray();
                JSONObject userMessage = new JSONObject();
                userMessage.put("role", "user");
                userMessage.put("content", text);
                messages.put(userMessage);
                requestBody.put("messages", messages);
                
                // 요청 전송
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = requestBody.toString().getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
                
                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    
                    // JSON 응답에서 토큰 수 추출
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    int tokenCount = jsonResponse.getInt("token_count");
                    
                    logDebug("텍스트 토큰화 완료: " + tokenCount + " 토큰");
                    final int finalTokenCount = tokenCount;
                    mainHandler.post(() -> callback.onSuccess(finalTokenCount));
                } else {
                    BufferedReader errorReader = new BufferedReader(
                            new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8));
                    StringBuilder errorResponse = new StringBuilder();
                    String line;
                    while ((line = errorReader.readLine()) != null) {
                        errorResponse.append(line);
                    }
                    errorReader.close();
                    
                    String errorMessage = "텍스트 토큰화 실패: " + responseCode + " " + errorResponse.toString();
                    logError(errorMessage, new IOException(errorMessage));
                    final String finalErrorMessage = errorMessage;
                    mainHandler.post(() -> callback.onFailure(finalErrorMessage));
                }
                
                connection.disconnect();
            } catch (Exception e) {
                String errorMessage = "텍스트 토큰화 중 오류 발생";
                logError(errorMessage, e);
                mainHandler.post(() -> callback.onFailure(errorMessage + ": " + e.getMessage()));
            }
        });
    }
    
    /**
     * 채팅 완료 API 호출
     */
    public void chatCompletion(List<ChatMessage> messages, ChatCompletionOptions options, final ChatCompletionCallback callback) {
        if (apiKey.isEmpty()) {
            logError("API 키가 설정되지 않았습니다", new IllegalStateException("API 키 없음"));
            mainHandler.post(() -> callback.onFailure("API 키가 설정되지 않았습니다"));
            return;
        }
        
        executor.execute(() -> {
            try {
                URL url = new URL(BASE_URL + "/chat/completions");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Authorization", "Bearer " + apiKey);
                connection.setDoOutput(true);
                
                // 요청 본문 준비
                JSONObject requestBody = new JSONObject();
                requestBody.put("model", options != null && options.model != null ? options.model : defaultModel);
                
                // 메시지 배열 구성
                JSONArray messagesArray = new JSONArray();
                for (ChatMessage message : messages) {
                    JSONObject messageObj = new JSONObject();
                    messageObj.put("role", message.role);
                    messageObj.put("content", message.content);
                    messagesArray.put(messageObj);
                }
                requestBody.put("messages", messagesArray);
                
                // 추가 옵션 설정
                if (options != null) {
                    if (options.temperature != null) requestBody.put("temperature", options.temperature);
                    if (options.topP != null) requestBody.put("top_p", options.topP);
                    if (options.topK != null) requestBody.put("top_k", options.topK);
                    if (options.maxTokens != null) requestBody.put("max_tokens", options.maxTokens);
                    if (options.repetitionPenalty != null) requestBody.put("repetition_penalty", options.repetitionPenalty);
                    if (options.presencePenalty != null) requestBody.put("presence_penalty", options.presencePenalty);
                    if (options.frequencyPenalty != null) requestBody.put("frequency_penalty", options.frequencyPenalty);
                    if (options.stream != null) requestBody.put("stream", options.stream);
                    if (options.seed != null) requestBody.put("seed", options.seed);
                    if (options.stopSequences != null && options.stopSequences.length > 0) {
                        JSONArray stopArray = new JSONArray();
                        for (String stop : options.stopSequences) {
                            stopArray.put(stop);
                        }
                        requestBody.put("stop", stopArray);
                    }
                }
                
                logDebug("API 요청: " + requestBody.toString());
                
                // 요청 전송
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = requestBody.toString().getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
                
                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    
                    // JSON 응답에서 응답 텍스트 추출
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray choicesArray = jsonResponse.getJSONArray("choices");
                    
                    if (choicesArray.length() > 0) {
                        JSONObject choice = choicesArray.getJSONObject(0);
                        JSONObject messageObj = choice.getJSONObject("message");
                        String content = messageObj.getString("content");
                        
                        logDebug("API 응답 받음: " + content.substring(0, Math.min(content.length(), 50)) + (content.length() > 50 ? "..." : ""));
                        
                        // 이벤트 리스너 호출
                        for (LlmResponseListener listener : listeners) {
                            final String finalContent = content;
                            mainHandler.post(() -> listener.onResponseReceived(finalContent));
                        }
                        
                        // 콜백 호출
                        final String finalContent = content;
                        mainHandler.post(() -> callback.onSuccess(finalContent));
                    } else {
                        String errorMessage = "응답에 메시지가 없습니다";
                        logError(errorMessage, new JSONException(errorMessage));
                        mainHandler.post(() -> callback.onFailure(errorMessage));
                    }
                } else {
                    BufferedReader errorReader = new BufferedReader(
                            new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8));
                    StringBuilder errorResponse = new StringBuilder();
                    String line;
                    while ((line = errorReader.readLine()) != null) {
                        errorResponse.append(line);
                    }
                    errorReader.close();
                    
                    String errorMessage = "API 호출 실패: " + responseCode + " " + errorResponse.toString();
                    logError(errorMessage, new IOException(errorMessage));
                    final String finalErrorMessage = errorMessage;
                    mainHandler.post(() -> callback.onFailure(finalErrorMessage));
                }
                
                connection.disconnect();
            } catch (Exception e) {
                String errorMessage = "API 호출 중 오류 발생";
                logError(errorMessage, e);
                mainHandler.post(() -> callback.onFailure(errorMessage + ": " + e.getMessage()));
            }
        });
    }
    
    /**
     * 간단한 메시지 전송 (기본 옵션 사용)
     */
    public void sendMessage(String message, final ChatCompletionCallback callback) {
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("system", "당신은 유용하고 친절한 키보드 어시스턴트입니다. 간결하게 답변해 주세요."));
        messages.add(new ChatMessage("user", message));
        
        ChatCompletionOptions options = new ChatCompletionOptions();
        options.maxTokens = 500;
        options.temperature = 0.7f;
        options.topP = 0.9f;
        
        chatCompletion(messages, options, callback);
    }
    
    /**
     * 연결 테스트
     */
    public void testConnection(final ConnectionTestCallback callback) {
        getAvailableModels(new ModelListCallback() {
            @Override
            public void onSuccess(List<String> models) {
                mainHandler.post(() -> callback.onSuccess("연결 성공! 사용 가능한 모델: " + models.size() + "개"));
            }
            
            @Override
            public void onFailure(String errorMessage) {
                mainHandler.post(() -> callback.onFailure("연결 실패: " + errorMessage));
            }
        });
    }
    
    /**
     * 모델 테스트
     */
    public void testModel(String model, final ConnectionTestCallback callback) {
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("user", "안녕하세요, 테스트 메시지입니다."));
        
        ChatCompletionOptions options = new ChatCompletionOptions();
        options.model = model;
        options.maxTokens = 100;
        
        chatCompletion(messages, options, new ChatCompletionCallback() {
            @Override
            public void onSuccess(String response) {
                mainHandler.post(() -> callback.onSuccess("모델 테스트 성공: " + response));
            }
            
            @Override
            public void onFailure(String errorMessage) {
                mainHandler.post(() -> callback.onFailure("모델 테스트 실패: " + errorMessage));
            }
        });
    }
    
    /**
     * 채팅 메시지 클래스
     */
    public static class ChatMessage {
        public final String role;
        public final String content;
        
        public ChatMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
    
    /**
     * 채팅 완료 옵션 클래스
     */
    public static class ChatCompletionOptions {
        public String model;
        public Float temperature;
        public Float topP;
        public Integer topK;
        public Integer maxTokens;
        public Float repetitionPenalty;
        public Float presencePenalty;
        public Float frequencyPenalty;
        public Boolean stream;
        public Integer seed;
        public String[] stopSequences;
    }
    
    /**
     * 로그 레벨 enum
     */
    public enum LogLevel {
        DEBUG, INFO, WARNING, ERROR
    }
    
    /**
     * 응답 리스너 인터페이스
     */
    public interface LlmResponseListener {
        void onResponseReceived(String response);
    }
    
    /**
     * 로그 리스너 인터페이스
     */
    public interface LlmLogListener {
        void onLogMessage(LogLevel level, String message);
    }
    
    /**
     * 모델 목록 콜백 인터페이스
     */
    public interface ModelListCallback {
        void onSuccess(List<String> models);
        void onFailure(String errorMessage);
    }
    
    /**
     * 토큰화 콜백 인터페이스
     */
    public interface TokenizeCallback {
        void onSuccess(int tokenCount);
        void onFailure(String errorMessage);
    }
    
    /**
     * 채팅 완료 콜백 인터페이스
     */
    public interface ChatCompletionCallback {
        void onSuccess(String response);
        void onFailure(String errorMessage);
    }
    
    /**
     * 연결 테스트 콜백 인터페이스
     */
    public interface ConnectionTestCallback {
        void onSuccess(String message);
        void onFailure(String errorMessage);
    }
} 