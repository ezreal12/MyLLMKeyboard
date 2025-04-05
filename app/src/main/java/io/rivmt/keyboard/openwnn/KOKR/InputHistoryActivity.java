package io.rivmt.keyboard.openwnn.KOKR;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import io.rivmt.keyboard.openwnn.R;

/**
 * 사용자 입력 기록을 표시하는 액티비티
 */
public class InputHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView emptyView;
    private InputHistoryAdapter adapter;
    private InputHistoryManager historyManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_input_history);

        // 툴바 설정
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("입력 기록");
        }

        // 뷰 초기화
        recyclerView = findViewById(R.id.recycler_view);
        emptyView = findViewById(R.id.empty_view);
        
        // 레이아웃 매니저 설정
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        // 히스토리 매니저 초기화
        historyManager = InputHistoryManager.getInstance(this);
        
        // 어댑터 설정
        loadHistoryData();
    }

    /**
     * 히스토리 데이터 로드 및 표시
     */
    private void loadHistoryData() {
        List<InputHistoryManager.InputHistory> historyList = historyManager.getAllHistory();
        
        if (historyList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            
            adapter = new InputHistoryAdapter(historyList);
            recyclerView.setAdapter(adapter);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * 입력 기록 어댑터 클래스
     */
    private static class InputHistoryAdapter extends RecyclerView.Adapter<InputHistoryAdapter.ViewHolder> {
        
        private final List<InputHistoryManager.InputHistory> historyList;
        
        public InputHistoryAdapter(List<InputHistoryManager.InputHistory> historyList) {
            this.historyList = historyList;
        }
        
        @Override
        public ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            View view = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_input_history, parent, false);
            return new ViewHolder(view);
        }
        
        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            InputHistoryManager.InputHistory history = historyList.get(position);
            holder.textContent.setText(history.getText());
            holder.textTimestamp.setText(history.getTimestamp());
            holder.textAppName.setText(history.getApplicationName());
        }
        
        @Override
        public int getItemCount() {
            return historyList.size();
        }
        
        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView textContent;
            TextView textTimestamp;
            TextView textAppName;
            
            public ViewHolder(View itemView) {
                super(itemView);
                textContent = itemView.findViewById(R.id.text_content);
                textTimestamp = itemView.findViewById(R.id.text_timestamp);
                textAppName = itemView.findViewById(R.id.text_app_name);
            }
        }
    }
} 