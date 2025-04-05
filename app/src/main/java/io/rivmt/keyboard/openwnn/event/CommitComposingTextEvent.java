package io.rivmt.keyboard.openwnn.event;

/**
 * 현재 조합 중인 텍스트를 확정하는 이벤트
 */
public class CommitComposingTextEvent extends OpenWnnEvent {
    private String text;

    /**
     * 기본 생성자
     */
    public CommitComposingTextEvent() {
        this.text = "";
    }

    /**
     * 텍스트를 지정하는 생성자
     * @param text 확정할 텍스트
     */
    public CommitComposingTextEvent(String text) {
        this.text = text;
    }

    /**
     * 확정할 텍스트를 가져옵니다.
     * @return 확정할 텍스트
     */
    public String getText() {
        return text;
    }

    /**
     * 확정할 텍스트를 설정합니다.
     * @param text 확정할 텍스트
     */
    public void setText(String text) {
        this.text = text;
    }
}
