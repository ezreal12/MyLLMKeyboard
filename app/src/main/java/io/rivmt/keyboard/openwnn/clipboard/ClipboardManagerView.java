package io.rivmt.keyboard.openwnn.clipboard;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import io.rivmt.keyboard.openwnn.OpenWnnKOKR;
import io.rivmt.keyboard.openwnn.R;

/**
 * 클립보드 관리 화면을 표시하는 뷰 클래스
 */
public class ClipboardManagerView {
    private static final String TAG = "ClipboardManagerView";
    
    private final Context context;
    private final View rootView;
    private final ClipboardManager clipboardManager;
    private final ListView listView;
    private final ClipboardAdapter adapter;
    private final OpenWnnKOKR keyboard;
    
    private OnKeyboardReturnListener keyboardReturnListener;
    
    /**
     * 키보드로 돌아가기 위한 인터페이스
     */
    public interface OnKeyboardReturnListener {
        void onReturnToKeyboard();
    }
    
    /**
     * 생성자
     */
    public ClipboardManagerView(Context context, OpenWnnKOKR keyboard) {
        this.context = context;
        this.keyboard = keyboard;
        this.clipboardManager = ClipboardManager.getInstance(context);
        
        // 클립보드 관리 화면 레이아웃 인플레이트
        LayoutInflater inflater = LayoutInflater.from(context);
        rootView = inflater.inflate(R.layout.clipboard_manager_view, null);
        
        // 리스트뷰 초기화
        listView = rootView.findViewById(R.id.clipboard_list);
        adapter = new ClipboardAdapter(context, clipboardManager.getItems());
        listView.setAdapter(adapter);
        
        // 리스트 항목 클릭 이벤트 처리
        listView.setOnItemClickListener((parent, view, position, id) -> {
            try {
                ClipboardItem item = adapter.getItem(position);
                if (item != null) {
                    Log.d(TAG, "클립보드 아이템 선택: " + item.getText());
                    
                    // 입력창에 텍스트 직접 삽입
                    insertTextToInput(item.getText());
                    
                    // 키보드로 돌아가기
                    if (keyboardReturnListener != null) {
                        keyboardReturnListener.onReturnToKeyboard();
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "클립보드 아이템 선택 중 오류", e);
            }
        });
        
        // 키보드로 돌아가기 버튼 이벤트 처리
        LinearLayout btnBackToKeyboard = rootView.findViewById(R.id.btn_back_to_keyboard);
        btnBackToKeyboard.setOnClickListener(v -> {
            if (keyboardReturnListener != null) {
                keyboardReturnListener.onReturnToKeyboard();
            }
        });
    }
    
    /**
     * 루트 뷰 반환
     */
    public View getRootView() {
        return rootView;
    }
    
    /**
     * 키보드 돌아가기 리스너 설정
     */
    public void setOnKeyboardReturnListener(OnKeyboardReturnListener listener) {
        this.keyboardReturnListener = listener;
    }
    
    /**
     * 클립보드 목록 갱신
     */
    public void refreshClipboardList() {
        try {
            Log.d(TAG, "클립보드 목록 갱신 시작");
            adapter.clear();
            List<ClipboardItem> items = clipboardManager.getItems();
            adapter.addAll(items);
            adapter.notifyDataSetChanged();
            Log.d(TAG, "클립보드 목록 갱신 완료: " + items.size() + "개 항목");
        } catch (Exception e) {
            Log.e(TAG, "클립보드 목록 갱신 중 오류", e);
        }
    }
    
    /**
     * 입력창에 텍스트 삽입
     */
    private void insertTextToInput(String text) {
        if (keyboard != null && text != null && !text.isEmpty()) {
            try {
                keyboard.commitText(text);
                Log.d(TAG, "텍스트를 입력창에 삽입: " + text);
            } catch (Exception e) {
                Log.e(TAG, "텍스트 삽입 중 오류", e);
            }
        }
    }
    
    /**
     * 클립보드 어댑터 클래스
     */
    private class ClipboardAdapter extends ArrayAdapter<ClipboardItem> {
        
        public ClipboardAdapter(Context context, List<ClipboardItem> items) {
            super(context, 0, items);
        }
        
        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_clipboard, parent, false);
            }
            
            try {
                ClipboardItem item = getItem(position);
                if (item != null) {
                    TextView textView = convertView.findViewById(R.id.clipboard_text);
                    ImageButton deleteButton = convertView.findViewById(R.id.clipboard_delete);
                    
                    // 텍스트 설정
                    textView.setText(item.getText());
                    
                    // 삭제 버튼 클릭 이벤트 처리
                    deleteButton.setOnClickListener(v -> {
                        try {
                            String itemText = item.getText();
                            
                            Log.d(TAG, "클립보드 아이템 삭제 요청: " + itemText);
                            clipboardManager.removeItemByText(itemText);
                            
                            // 목록 갱신
                            refreshClipboardList();
                            
                            // 삭제 알림
                            Toast.makeText(context, "항목이 삭제되었습니다", Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            Log.e(TAG, "클립보드 아이템 삭제 중 오류", e);
                            Toast.makeText(context, "삭제 중 오류가 발생했습니다", Toast.LENGTH_SHORT).show();
                        }
                    });

                    // 복사 버튼 클릭 이벤트 처리
                    ImageButton copyButton = convertView.findViewById(R.id.clipboard_copy);
                    if (copyButton != null) {
                        copyButton.setOnClickListener(v -> {
                            try {
                                // 입력창에 텍스트 직접 삽입
                                String itemText = item.getText();
                                
                                Log.d(TAG, "클립보드 아이템 입력: " + itemText);
                                insertTextToInput(itemText);
                                
                                Toast.makeText(context, "입력창에 삽입됨", Toast.LENGTH_SHORT).show();
                                
                                // 키보드로 돌아가기
                                if (keyboardReturnListener != null) {
                                    keyboardReturnListener.onReturnToKeyboard();
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "클립보드 아이템 입력 중 오류", e);
                                Toast.makeText(context, "입력 중 오류가 발생했습니다", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                    
                    // 타임스탬프 표시 (선택 사항)
                    TextView timestampView = convertView.findViewById(R.id.clipboard_timestamp);
                    if (timestampView != null) {
                        SimpleDateFormat sdf = new SimpleDateFormat("yy/MM/dd HH:mm", Locale.getDefault());
                        String formattedTime = sdf.format(new Date(item.getTimestamp()));
                        timestampView.setText(formattedTime);
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "클립보드 아이템 뷰 생성 중 오류", e);
            }
            
            return convertView;
        }
    }
} 