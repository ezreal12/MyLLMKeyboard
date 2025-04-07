package io.rivmt.keyboard.openwnn.clipboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * 클립보드 항목들을 관리하는 싱글톤 클래스
 */
public class ClipboardManager {
    private static final String TAG = "ClipboardManager";
    private static final String PREF_CLIPBOARD_ITEMS = "clipboard_items";
    private static final int MAX_ITEMS = 30;
    
    private static ClipboardManager instance;
    private final Context context;
    private List<ClipboardItem> clipboardItems;
    
    // 시스템 클립보드 매니저
    private android.content.ClipboardManager systemClipboardManager;
    
    // 클립보드 변경 리스너
    private android.content.ClipboardManager.OnPrimaryClipChangedListener clipChangedListener;
    
    /**
     * 클립보드 관리자 인스턴스 가져오기
     */
    public static synchronized ClipboardManager getInstance(Context context) {
        if (instance == null) {
            instance = new ClipboardManager(context.getApplicationContext());
        }
        return instance;
    }
    
    /**
     * 생성자
     */
    private ClipboardManager(Context context) {
        this.context = context;
        this.clipboardItems = new ArrayList<>();
        
        // 시스템 클립보드 매니저 초기화
        systemClipboardManager = (android.content.ClipboardManager) 
                context.getSystemService(Context.CLIPBOARD_SERVICE);
        
        // 클립보드 변경 리스너 설정
        setupClipboardListener();
        
        // 저장된 클립보드 항목 로드
        loadItems();
    }
    
    /**
     * 시스템 클립보드 리스너 설정
     */
    private void setupClipboardListener() {
        if (systemClipboardManager == null) return;
        
        // 이전 리스너 제거
        if (clipChangedListener != null) {
            try {
                systemClipboardManager.removePrimaryClipChangedListener(clipChangedListener);
            } catch (Exception e) {
                Log.e(TAG, "리스너 제거 오류", e);
            }
        }
        
        // 새 리스너 생성 및 등록
        clipChangedListener = new android.content.ClipboardManager.OnPrimaryClipChangedListener() {
            @Override
            public void onPrimaryClipChanged() {
                // 시스템 클립보드에서 텍스트 가져오기
                checkSystemClipboard();
            }
        };
        
        try {
            systemClipboardManager.addPrimaryClipChangedListener(clipChangedListener);
        } catch (Exception e) {
            Log.e(TAG, "리스너 등록 오류", e);
        }
    }
    
    /**
     * 시스템 클립보드 체크 및 항목 추가
     */
    public void checkSystemClipboard() {
        if (systemClipboardManager == null) return;
        
        try {
            if (!systemClipboardManager.hasPrimaryClip()) return;
            
            if (systemClipboardManager.getPrimaryClipDescription() != null &&
                    systemClipboardManager.getPrimaryClipDescription().hasMimeType("text/plain")) {
                
                android.content.ClipData clipData = systemClipboardManager.getPrimaryClip();
                if (clipData != null && clipData.getItemCount() > 0) {
                    android.content.ClipData.Item item = clipData.getItemAt(0);
                    CharSequence text = item.getText();
                    
                    if (text != null && text.length() > 0) {
                        // 클립보드 항목 추가
                        String clipText = text.toString();
                        Log.d(TAG, "시스템 클립보드에서 감지: " + clipText);
                        addItem(clipText);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "시스템 클립보드 접근 오류", e);
        }
    }
    
    /**
     * 클립보드 항목 목록 가져오기
     */
    public List<ClipboardItem> getItems() {
        // 현재 시스템 클립보드 확인
        checkSystemClipboard();
        return new ArrayList<>(clipboardItems);
    }
    
    /**
     * 클립보드에 항목 추가
     */
    public void addItem(String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        
        Log.d(TAG, "항목 추가 시도: " + text);
        
        // 중복 텍스트 제거
        boolean duplicateFound = false;
        for (int i = 0; i < clipboardItems.size(); i++) {
            if (clipboardItems.get(i).getText().equals(text)) {
                clipboardItems.remove(i);
                duplicateFound = true;
                Log.d(TAG, "중복 항목 제거됨");
                break;
            }
        }
        
        // 새 항목 추가
        ClipboardItem item = new ClipboardItem(text);
        clipboardItems.add(0, item);
        Log.d(TAG, "새 항목 추가됨: " + text);
        
        // 최대 항목 수 체크
        if (clipboardItems.size() > MAX_ITEMS) {
            clipboardItems = new ArrayList<>(clipboardItems.subList(0, MAX_ITEMS));
            Log.d(TAG, "최대 항목 수 초과로 오래된 항목 제거됨");
        }
        
        saveItems();
    }
    
    /**
     * 시스템 클립보드에 텍스트 복사
     */
    public void copyToSystemClipboard(String text) {
        if (systemClipboardManager != null && text != null && !text.isEmpty()) {
            try {
                android.content.ClipData clipData = android.content.ClipData.newPlainText("MyLLMKeyboard", text);
                systemClipboardManager.setPrimaryClip(clipData);
                Log.d(TAG, "시스템 클립보드에 복사됨: " + text);
            } catch (Exception e) {
                Log.e(TAG, "시스템 클립보드에 복사 오류", e);
            }
        }
    }
    
    /**
     * 클립보드에서 특정 위치의 항목 삭제
     */
    public void removeItem(int position) {
        if (position >= 0 && position < clipboardItems.size()) {
            Log.d(TAG, "위치로 항목 삭제: " + position + ", 텍스트: " + clipboardItems.get(position).getText());
            clipboardItems.remove(position);
            saveItems();
        } else {
            Log.e(TAG, "유효하지 않은 위치로 항목 삭제 시도: " + position);
        }
    }
    
    /**
     * 텍스트로 클립보드 항목 삭제
     */
    public void removeItemByText(String text) {
        if (text == null || text.isEmpty()) {
            return;
        }
        
        boolean removed = false;
        for (int i = 0; i < clipboardItems.size(); i++) {
            if (clipboardItems.get(i).getText().equals(text)) {
                clipboardItems.remove(i);
                removed = true;
                Log.d(TAG, "텍스트로 항목 삭제: " + text);
                break;
            }
        }
        
        if (removed) {
            saveItems();
        } else {
            Log.e(TAG, "텍스트를 찾을 수 없어 항목 삭제 실패: " + text);
        }
    }
    
    /**
     * 모든 클립보드 항목 삭제
     */
    public void clearItems() {
        Log.d(TAG, "모든 항목 삭제");
        clipboardItems.clear();
        saveItems();
    }
    
    /**
     * 클립보드 항목 목록 저장
     */
    private void saveItems() {
        try {
            JSONArray jsonArray = new JSONArray();
            
            for (ClipboardItem item : clipboardItems) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("text", item.getText());
                jsonObject.put("timestamp", item.getTimestamp());
                jsonArray.put(jsonObject);
            }
            
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(PREF_CLIPBOARD_ITEMS, jsonArray.toString());
            editor.apply();
            
            Log.d(TAG, "클립보드 항목 저장 완료: " + clipboardItems.size() + "개");
            
        } catch (JSONException e) {
            Log.e(TAG, "클립보드 항목 저장 중 오류 발생", e);
        }
    }
    
    /**
     * 저장된 클립보드 항목 목록 불러오기
     */
    private void loadItems() {
        clipboardItems.clear();
        
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        String json = prefs.getString(PREF_CLIPBOARD_ITEMS, null);
        
        if (json != null) {
            try {
                JSONArray jsonArray = new JSONArray(json);
                
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    String text = jsonObject.getString("text");
                    long timestamp = jsonObject.getLong("timestamp");
                    clipboardItems.add(new ClipboardItem(text, timestamp));
                }
                
                Log.d(TAG, "클립보드 항목 로드 완료: " + clipboardItems.size() + "개");
                
            } catch (JSONException e) {
                Log.e(TAG, "클립보드 항목 불러오기 중 오류 발생", e);
            }
        }
        
        // 시스템 클립보드 확인
        checkSystemClipboard();
    }
    
    /**
     * 리소스 정리
     */
    public void destroy() {
        if (systemClipboardManager != null && clipChangedListener != null) {
            try {
                systemClipboardManager.removePrimaryClipChangedListener(clipChangedListener);
                Log.d(TAG, "클립보드 리스너 제거됨");
            } catch (Exception e) {
                Log.e(TAG, "리스너 제거 오류", e);
            }
        }
    }
} 