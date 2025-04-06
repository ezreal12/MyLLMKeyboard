package io.rivmt.keyboard.openwnn.llm;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import io.rivmt.keyboard.openwnn.R;

/**
 * LLM 로그 확인 및 테스트 액티비티
 */
public class LlmLogViewerActivity extends AppCompatActivity implements LlmLogManager.LogListener {
    private TextView logContentView;
    private EditText apiKeyEditText;
    private Spinner modelSpinner;
    private Button testConnectionButton;
    private Button testModelButton;
    private Button refreshLogButton;
    private Button saveSettingsButton;
    
    private LlmApiClient apiClient;
    private LlmLogManager logManager;
    
    private List<String> availableModels = new ArrayList<>();
    private ArrayAdapter<String> modelAdapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_llm_log_viewer);
        
        // UI 초기화
        initUI();
        
        // 클라이언트 및 로그 매니저 초기화
        apiClient = LlmApiClient.getInstance(this);
        logManager = LlmLogManager.getInstance(this);
        
        // 설정 로드
        loadSettings();
        
        // 로그 리스너 등록
        logManager.addLogListener(this);
        
        // 로그 표시
        refreshLog();
        
        // 모델 목록 로드
        loadModelList();
    }
    
    @Override
    protected void onDestroy() {
        // 로그 리스너 해제
        logManager.removeLogListener(this);
        super.onDestroy();
    }
    
    /**
     * UI 초기화
     */
    private void initUI() {
        // 로그 내용 표시 텍스트뷰
        logContentView = findViewById(R.id.logContentView);
        logContentView.setMovementMethod(new ScrollingMovementMethod());
        
        // API 키 입력
        apiKeyEditText = findViewById(R.id.apiKeyEditText);
        
        // 모델 선택 스피너
        modelSpinner = findViewById(R.id.modelSpinner);
        modelAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, availableModels);
        modelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        modelSpinner.setAdapter(modelAdapter);
        
        // 테스트 버튼
        testConnectionButton = findViewById(R.id.testConnectionButton);
        testConnectionButton.setOnClickListener(v -> testConnection());
        
        testModelButton = findViewById(R.id.testModelButton);
        testModelButton.setOnClickListener(v -> testModel());
        
        // 로그 새로고침 버튼
        refreshLogButton = findViewById(R.id.refreshLogButton);
        refreshLogButton.setOnClickListener(v -> refreshLog());
        
        // 설정 저장 버튼
        saveSettingsButton = findViewById(R.id.saveSettingsButton);
        saveSettingsButton.setOnClickListener(v -> saveSettings());
    }
    
    /**
     * 설정 로드
     */
    private void loadSettings() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        String apiKey = prefs.getString("llm_api_key", "");
        apiKeyEditText.setText(apiKey);
    }
    
    /**
     * 설정 저장
     */
    private void saveSettings() {
        String apiKey = apiKeyEditText.getText().toString().trim();
        String selectedModel = modelSpinner.getSelectedItem() != null ? 
                modelSpinner.getSelectedItem().toString() : "";
        
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("llm_api_key", apiKey);
        if (!selectedModel.isEmpty()) {
            editor.putString("llm_default_model", selectedModel);
        }
        editor.apply();
        
        // API 클라이언트에 설정 적용
        apiClient.setApiKey(apiKey);
        if (!selectedModel.isEmpty()) {
            apiClient.setDefaultModel(selectedModel);
        }
        
        Toast.makeText(this, "설정이 저장되었습니다.", Toast.LENGTH_SHORT).show();
        
        // 로그에 기록
        logManager.addLogMessage("설정 저장: API 키 및 모델 업데이트됨");
    }
    
    /**
     * 로그 새로고침
     */
    private void refreshLog() {
        logManager.getCurrentLogContents(new LlmLogManager.LogContentCallback() {
            @Override
            public void onLogContentLoaded(String content) {
                logContentView.setText(content);
                // 로그 내용의 끝으로 스크롤
                logContentView.post(() -> {
                    final int scrollAmount = logContentView.getLayout().getLineTop(logContentView.getLineCount()) - logContentView.getHeight();
                    if (scrollAmount > 0) {
                        logContentView.scrollTo(0, scrollAmount);
                    } else {
                        logContentView.scrollTo(0, 0);
                    }
                });
            }
            
            @Override
            public void onLogContentLoadFailed(String errorMessage) {
                Toast.makeText(LlmLogViewerActivity.this, 
                        "로그 로드 실패: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * 모델 목록 로드
     */
    private void loadModelList() {
        // 기본값 추가
        if (availableModels.isEmpty()) {
            availableModels.add("Mistral-Nemo-12B-Instruct-2407");
            modelAdapter.notifyDataSetChanged();
        }
        
        // 저장된 기본 모델 선택
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        String defaultModel = prefs.getString("llm_default_model", "Mistral-Nemo-12B-Instruct-2407");
        setSelectedModel(defaultModel);
        
        // API에서 모델 목록 가져오기
        String apiKey = apiKeyEditText.getText().toString().trim();
        if (!apiKey.isEmpty()) {
            apiClient.setApiKey(apiKey);
            apiClient.getAvailableModels(new LlmApiClient.ModelListCallback() {
                @Override
                public void onSuccess(List<String> models) {
                    availableModels.clear();
                    availableModels.addAll(models);
                    modelAdapter.notifyDataSetChanged();
                    setSelectedModel(defaultModel);
                }
                
                @Override
                public void onFailure(String errorMessage) {
                    Toast.makeText(LlmLogViewerActivity.this, 
                            "모델 목록 로드 실패: " + errorMessage, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
    
    /**
     * 모델 선택
     */
    private void setSelectedModel(String modelName) {
        for (int i = 0; i < availableModels.size(); i++) {
            if (availableModels.get(i).equals(modelName)) {
                modelSpinner.setSelection(i);
                return;
            }
        }
    }
    
    /**
     * 연결 테스트
     */
    private void testConnection() {
        String apiKey = apiKeyEditText.getText().toString().trim();
        if (apiKey.isEmpty()) {
            Toast.makeText(this, "API 키를 입력해주세요", Toast.LENGTH_SHORT).show();
            return;
        }
        
        apiClient.setApiKey(apiKey);
        Toast.makeText(this, "연결 테스트 중...", Toast.LENGTH_SHORT).show();
        
        apiClient.testConnection(new LlmApiClient.ConnectionTestCallback() {
            @Override
            public void onSuccess(String message) {
                showDialog("연결 테스트 성공", message);
            }
            
            @Override
            public void onFailure(String errorMessage) {
                showDialog("연결 테스트 실패", errorMessage);
            }
        });
    }
    
    /**
     * 모델 테스트
     */
    private void testModel() {
        String apiKey = apiKeyEditText.getText().toString().trim();
        if (apiKey.isEmpty()) {
            Toast.makeText(this, "API 키를 입력해주세요", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (modelSpinner.getSelectedItem() == null) {
            Toast.makeText(this, "모델을 선택해주세요", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String selectedModel = modelSpinner.getSelectedItem().toString();
        apiClient.setApiKey(apiKey);
        
        Toast.makeText(this, selectedModel + " 모델 테스트 중...", Toast.LENGTH_SHORT).show();
        
        apiClient.testModel(selectedModel, new LlmApiClient.ConnectionTestCallback() {
            @Override
            public void onSuccess(String message) {
                showDialog("모델 테스트 성공", message);
            }
            
            @Override
            public void onFailure(String errorMessage) {
                showDialog("모델 테스트 실패", errorMessage);
            }
        });
    }
    
    /**
     * 다이얼로그 표시
     */
    private void showDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("확인", null)
                .show();
    }
    
    /**
     * LlmLogManager.LogListener 구현
     */
    @Override
    public void onNewLogEntry(String entry) {
        logContentView.append(entry + "\n");
        // 로그 내용의 끝으로 스크롤
        logContentView.post(() -> {
            final int scrollAmount = logContentView.getLayout().getLineTop(logContentView.getLineCount()) - logContentView.getHeight();
            if (scrollAmount > 0) {
                logContentView.scrollTo(0, scrollAmount);
            } else {
                logContentView.scrollTo(0, 0);
            }
        });
    }
} 