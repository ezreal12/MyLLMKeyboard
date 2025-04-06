package io.rivmt.keyboard.openwnn.llm;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * LLM API 호출 로그 관리 클래스
 */
public class LlmLogManager implements LlmApiClient.LlmLogListener {
    private static final String TAG = "LlmLogManager";
    private static final String LOG_DIRECTORY = "llm_logs";
    private static final String LOG_FILE_PREFIX = "llm_log_";
    private static final String LOG_FILE_EXTENSION = ".txt";
    private static final int MAX_LOG_FILES = 10;
    private static final int MAX_LOG_SIZE_PER_FILE = 1024 * 1024; // 1MB
    
    // 싱글톤 인스턴스
    private static LlmLogManager instance;
    
    // 컨텍스트
    private Context context;
    
    // 현재 로그 파일
    private File currentLogFile;
    
    // 스레드 풀
    private final ExecutorService executor;
    
    // 메인 스레드 핸들러
    private final Handler mainHandler;
    
    // 로그 리스너 목록
    private final List<LogListener> listeners = new ArrayList<>();
    
    /**
     * 싱글톤 인스턴스 가져오기
     */
    public static synchronized LlmLogManager getInstance(Context context) {
        if (instance == null) {
            instance = new LlmLogManager(context);
        }
        return instance;
    }
    
    /**
     * 생성자
     */
    private LlmLogManager(Context context) {
        this.context = context.getApplicationContext();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
        
        // 디렉토리 생성 및 현재 로그 파일 준비
        prepareLogs();
        
        // API 클라이언트에 로그 리스너 등록
        LlmApiClient.getInstance(context).addLogListener(this);
    }
    
    /**
     * 로그 준비 (디렉토리 생성 및 현재 로그 파일 결정)
     */
    private void prepareLogs() {
        executor.execute(() -> {
            try {
                File logDir = new File(context.getFilesDir(), LOG_DIRECTORY);
                if (!logDir.exists()) {
                    if (!logDir.mkdirs()) {
                        Log.e(TAG, "로그 디렉토리 생성 실패: " + logDir.getAbsolutePath());
                        return;
                    }
                }
                
                // 현재 로그 파일 결정
                currentLogFile = getOrCreateCurrentLogFile(logDir);
                
                // 오래된 로그 파일 정리
                cleanupOldLogs(logDir);
            } catch (Exception e) {
                Log.e(TAG, "로그 준비 중 오류 발생", e);
            }
        });
    }
    
    /**
     * 현재 로그 파일 가져오기 또는 생성
     */
    private File getOrCreateCurrentLogFile(File logDir) {
        // 현재 날짜로 파일명 생성
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String fileName = LOG_FILE_PREFIX + timestamp + LOG_FILE_EXTENSION;
        return new File(logDir, fileName);
    }
    
    /**
     * 오래된 로그 파일 정리
     */
    private void cleanupOldLogs(File logDir) {
        File[] logFiles = logDir.listFiles((dir, name) -> 
                name.startsWith(LOG_FILE_PREFIX) && name.endsWith(LOG_FILE_EXTENSION));
        
        if (logFiles != null && logFiles.length > MAX_LOG_FILES) {
            // 파일 날짜 기준으로 정렬
            java.util.Arrays.sort(logFiles, (f1, f2) -> Long.compare(f1.lastModified(), f2.lastModified()));
            
            // 가장 오래된 파일부터 삭제
            for (int i = 0; i < logFiles.length - MAX_LOG_FILES; i++) {
                if (!logFiles[i].delete()) {
                    Log.w(TAG, "로그 파일 삭제 실패: " + logFiles[i].getName());
                }
            }
        }
    }
    
    /**
     * 로그 리스너 인터페이스
     */
    public interface LogListener {
        void onNewLogEntry(String entry);
    }
    
    /**
     * 로그 리스너 추가
     */
    public void addLogListener(LogListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }
    
    /**
     * 로그 리스너 제거
     */
    public void removeLogListener(LogListener listener) {
        listeners.remove(listener);
    }
    
    /**
     * LlmApiClient.LlmLogListener 구현
     */
    @Override
    public void onLogMessage(LlmApiClient.LogLevel level, String message) {
        String logEntry = formatLogEntry(level, message);
        writeLogToFile(logEntry);
        notifyListeners(logEntry);
    }
    
    /**
     * 로그 메시지 포맷
     */
    private String formatLogEntry(LlmApiClient.LogLevel level, String message) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(new Date());
        return String.format("[%s] %s: %s", timestamp, level.name(), message);
    }
    
    /**
     * 로그 파일에 기록
     */
    private void writeLogToFile(String logEntry) {
        executor.execute(() -> {
            try {
                // 현재 로그 파일이 너무 크면 새 파일 생성
                if (currentLogFile.exists() && currentLogFile.length() > MAX_LOG_SIZE_PER_FILE) {
                    File logDir = currentLogFile.getParentFile();
                    currentLogFile = getOrCreateCurrentLogFile(logDir);
                    cleanupOldLogs(logDir);
                }
                
                // 로그 파일에 추가
                try (PrintWriter writer = new PrintWriter(new FileOutputStream(currentLogFile, true))) {
                    writer.println(logEntry);
                }
            } catch (IOException e) {
                Log.e(TAG, "로그 파일 기록 중 오류 발생", e);
            }
        });
    }
    
    /**
     * 리스너에게 알림
     */
    private void notifyListeners(String logEntry) {
        for (LogListener listener : listeners) {
            mainHandler.post(() -> listener.onNewLogEntry(logEntry));
        }
    }
    
    /**
     * 모든 로그 파일 가져오기
     */
    public void getAllLogFiles(LogFilesCallback callback) {
        executor.execute(() -> {
            File logDir = new File(context.getFilesDir(), LOG_DIRECTORY);
            File[] logFiles = logDir.listFiles((dir, name) -> 
                    name.startsWith(LOG_FILE_PREFIX) && name.endsWith(LOG_FILE_EXTENSION));
            
            if (logFiles != null) {
                // 최신 파일이 먼저 오도록 정렬
                java.util.Arrays.sort(logFiles, (f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()));
                
                final List<File> result = new ArrayList<>(java.util.Arrays.asList(logFiles));
                mainHandler.post(() -> callback.onLogFilesLoaded(result));
            } else {
                mainHandler.post(() -> callback.onLogFilesLoaded(new ArrayList<>()));
            }
        });
    }
    
    /**
     * 로그 파일 내용 가져오기
     */
    public void getLogFileContents(File logFile, LogContentCallback callback) {
        executor.execute(() -> {
            try {
                StringBuilder content = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new FileReader(logFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        content.append(line).append("\n");
                    }
                }
                
                mainHandler.post(() -> callback.onLogContentLoaded(content.toString()));
            } catch (IOException e) {
                Log.e(TAG, "로그 파일 읽기 중 오류 발생", e);
                mainHandler.post(() -> callback.onLogContentLoadFailed("로그 파일 읽기 실패: " + e.getMessage()));
            }
        });
    }
    
    /**
     * 현재 로그 파일 내용 가져오기
     */
    public void getCurrentLogContents(LogContentCallback callback) {
        if (currentLogFile != null && currentLogFile.exists()) {
            getLogFileContents(currentLogFile, callback);
        } else {
            mainHandler.post(() -> callback.onLogContentLoaded(""));
        }
    }
    
    /**
     * 로그 파일 콜백 인터페이스
     */
    public interface LogFilesCallback {
        void onLogFilesLoaded(List<File> logFiles);
    }
    
    /**
     * 로그 내용 콜백 인터페이스
     */
    public interface LogContentCallback {
        void onLogContentLoaded(String content);
        void onLogContentLoadFailed(String errorMessage);
    }
    
    /**
     * 로그 메시지 직접 추가 (디버그용)
     */
    public void addLogMessage(String message) {
        onLogMessage(LlmApiClient.LogLevel.DEBUG, message);
    }
    
    /**
     * 에러 로그 직접 추가 
     */
    public void addErrorLog(String message, Throwable error) {
        onLogMessage(LlmApiClient.LogLevel.ERROR, message + ": " + error.getMessage());
    }
} 