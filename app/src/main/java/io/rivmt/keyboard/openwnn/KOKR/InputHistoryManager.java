package io.rivmt.keyboard.openwnn.KOKR;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONException;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 사용자 입력 기록을 관리하는 클래스
 */
public class InputHistoryManager {
    private static final String PREF_NAME = "input_history_pref";
    private static final String KEY_HISTORY = "input_history";
    private static final int MAX_HISTORY_COUNT = 100; // 최대 저장 개수

    private static InputHistoryManager instance;
    private final SharedPreferences preferences;
    private final List<InputHistory> historyList = new ArrayList<>();
    private boolean isInitialized = false;

    /**
     * 입력 기록 데이터 클래스
     */
    public static class InputHistory {
        private final String text;
        private final String timestamp;
        private final String applicationName;

        public InputHistory(String text, String timestamp, String applicationName) {
            this.text = text;
            this.timestamp = timestamp;
            this.applicationName = applicationName;
        }

        public String getText() {
            return text;
        }

        public String getTimestamp() {
            return timestamp;
        }

        public String getApplicationName() {
            return applicationName;
        }
    }

    private InputHistoryManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized InputHistoryManager getInstance(Context context) {
        if (instance == null) {
            instance = new InputHistoryManager(context.getApplicationContext());
        }
        return instance;
    }

    /**
     * 입력 기록 저장
     * @param text 저장할 텍스트
     * @param applicationName 애플리케이션 이름
     */
    public void saveInputHistory(String text, String applicationName) {
        if (TextUtils.isEmpty(text) || text.trim().isEmpty()) {
            return; // 빈 텍스트는 저장하지 않음
        }

        // 이미 저장된 데이터 불러오기
        if (!isInitialized) {
            loadHistoryFromPrefs();
        }

        // 현재 시간 가져오기
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String timestamp = sdf.format(new Date());

        // 새 기록 추가
        InputHistory history = new InputHistory(text, timestamp, applicationName);
        historyList.add(0, history); // 최신 기록이 맨 앞에 오도록

        // 최대 개수 초과 시 오래된 기록 삭제
        if (historyList.size() > MAX_HISTORY_COUNT) {
            historyList.subList(MAX_HISTORY_COUNT, historyList.size()).clear();
        }

        // 저장
        saveHistoryToPrefs();
    }

    /**
     * 모든 입력 기록 가져오기
     * @return 입력 기록 리스트
     */
    public List<InputHistory> getAllHistory() {
        if (!isInitialized) {
            loadHistoryFromPrefs();
        }
        return historyList;
    }

    /**
     * 모든 기록 삭제
     */
    public void clearAllHistory() {
        historyList.clear();
        preferences.edit().remove(KEY_HISTORY).apply();
        isInitialized = true;
    }

    /**
     * SharedPreferences에서 기록 로드
     */
    private void loadHistoryFromPrefs() {
        historyList.clear();
        String historyJson = preferences.getString(KEY_HISTORY, "[]");

        try {
            JSONArray jsonArray = new JSONArray(historyJson);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONArray item = jsonArray.getJSONArray(i);
                String text = item.getString(0);
                String timestamp = item.getString(1);
                String appName = item.length() > 2 ? item.getString(2) : "알 수 없음";
                
                historyList.add(new InputHistory(text, timestamp, appName));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        isInitialized = true;
    }

    /**
     * SharedPreferences에 기록 저장
     */
    private void saveHistoryToPrefs() {
        try {
            JSONArray jsonArray = new JSONArray();
            for (InputHistory history : historyList) {
                JSONArray item = new JSONArray();
                item.put(history.getText());
                item.put(history.getTimestamp());
                item.put(history.getApplicationName());
                jsonArray.put(item);
            }
            
            preferences.edit().putString(KEY_HISTORY, jsonArray.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
} 