package io.rivmt.keyboard.openwnn.clipboard;

import java.util.Date;

/**
 * 클립보드 항목을 나타내는 데이터 클래스
 */
public class ClipboardItem {
    private String text;
    private long timestamp;
    
    public ClipboardItem(String text) {
        this.text = text;
        this.timestamp = new Date().getTime();
    }
    
    public ClipboardItem(String text, long timestamp) {
        this.text = text;
        this.timestamp = timestamp;
    }
    
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        ClipboardItem that = (ClipboardItem) obj;
        return text != null ? text.equals(that.text) : that.text == null;
    }
    
    @Override
    public int hashCode() {
        return text != null ? text.hashCode() : 0;
    }
} 