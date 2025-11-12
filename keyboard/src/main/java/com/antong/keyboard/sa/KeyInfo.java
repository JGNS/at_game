package com.antong.keyboard.sa;

import androidx.annotation.Keep;

import java.io.Serializable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Keep
public class KeyInfo implements Serializable {

    private UUID id;
    private int top;
    private int left;
    private int width;
    private int zoom;
    private String text;
    private String type;
    private int opacity;
    private int click;
    private int inputOp;
    private int height;
    private List<KeyInfo> composeArr;
    private boolean zoomChange;
    private boolean opacityChange;
    private boolean textChange;
    private boolean listChange;
    
    // 新JSON格式支持的字段
    private String backgroundImage;           // 默认背景图片URL
    private String backgroundImagePressed;    // 按下状态背景图片URL
    private String zoneBackgroundImage;       // 摇杆区域背景图片URL
    private String stickBackgroundImage;      // 摇杆背景图片URL
    private String stickBackgroundImageActive;// 摇杆激活状态背景图片URL
    private String keyCode;                   // 键盘映射码（用于keyboard类型）KeyD
    private List<String> keyCodes;            // 组合键映射码列表
    private Map<String, Integer> directionMappings; // 摇杆方向映射 key=方向("up","down","left","right"), value=inputOp
    private float scale = 1.0f;               // View整体缩放倍数（默认1.0）
    private String mouseButton;               // 鼠标按钮类型："left", "right", "middle"

    public KeyInfo(int top, int left, int width, int zoom, String text, String type, int opacity, int click, int inputOp, int height, List<KeyInfo> composeArr) {
        this.id = UUID.randomUUID();
        this.top = top;
        this.left = left;
        this.width = width;
        this.zoom = zoom;
        this.text = text;
        this.type = type;
        this.opacity = opacity;
        this.click = click;
        this.inputOp = inputOp;
        this.height = height;
        this.composeArr = composeArr;
        this.zoomChange = false;
        this.opacityChange = false;
        this.textChange = false;
        this.listChange = false;
    }
    
    public KeyInfo() {
        this.id = UUID.randomUUID();
        this.zoomChange = false;
        this.opacityChange = false;
        this.textChange = false;
        this.listChange = false;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public int getTop() {
        return top;
    }

    public void setTop(int top) {
        this.top = top;
    }

    public int getLeft() {
        return left;
    }

    public void setLeft(int left) {
        this.left = left;
    }

    public int getWidth() {
        return (int) (width * (zoom / 100f * 2.25f));
//        return width;
    }

    public int getZoom() {
        return zoom;
    }

    public void setZoom(int zoom) {
        this.zoom = zoom;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getOpacity() {
        return opacity;
    }

    public void setOpacity(int opacity) {
        this.opacity = opacity;
    }

    public int getClick() {
        return click;
    }

    public void setClick(int click) {
        this.click = click;
    }

    public int getInputOp() {
        return inputOp;
    }

    public int getHeight() {
        return (int) (height * (zoom / 100f * 2.25f));
//        return height;
    }

    public List<KeyInfo> getComposeArr() {
        return composeArr;
    }

    public void setComposeArr(List<KeyInfo> composeArr) {
        this.composeArr = composeArr;
    }

    public boolean isZoomChange() {
        return zoomChange;
    }

    public void setZoomChange(boolean zoomChange) {
        this.zoomChange = zoomChange;
    }

    public boolean isOpacityChange() {
        return opacityChange;
    }

    public void setOpacityChange(boolean opacityChange) {
        this.opacityChange = opacityChange;
    }

    public boolean isTextChange() {
        return textChange;
    }

    public void setTextChange(boolean textChange) {
        this.textChange = textChange;
    }

    public boolean isListChange() {
        return listChange;
    }

    public void setListChange(boolean listChange) {
        this.listChange = listChange;
    }

    public float getWidthInFloat() {
        return width * (zoom / 100f * 2.25f);
    }

    public float getHeightInFloat() {
        return height * (zoom / 100f * 2.25f);
    }

    public void changeZoom(int zoom) {
        this.zoom = zoom;
        this.zoomChange = true;
    }

    public void changeOpacity(int opacity) {
        this.opacity = opacity;
        this.opacityChange = true;
    }

    public void changePosition(int left, int top) {
        this.left = left;
        this.top = top;
    }

    public void changeText(String text) {
        this.text = text;
        this.textChange = true;
    }

    public void changeList(List<KeyInfo> composeArr) {
        this.composeArr = composeArr;
        this.listChange = true;
    }

    public void updateChange(boolean changeStatus) {
        this.textChange = changeStatus;
        this.zoomChange = changeStatus;
        this.opacityChange = changeStatus;
        this.listChange = changeStatus;
    }

    public KeyInfo copy() {
        KeyInfo copy = new KeyInfo(
                this.top,
                this.left,
                this.width,
                this.zoom,
                this.text,
                this.type,
                this.opacity,
                this.click, this.inputOp,
                this.height, this.composeArr);
        copy.backgroundImage = this.backgroundImage;
        copy.backgroundImagePressed = this.backgroundImagePressed;
        copy.zoneBackgroundImage = this.zoneBackgroundImage;
        copy.stickBackgroundImage = this.stickBackgroundImage;
        copy.stickBackgroundImageActive = this.stickBackgroundImageActive;
        copy.keyCode = this.keyCode;
        copy.keyCodes = this.keyCodes;
        copy.scale = this.scale;
        copy.mouseButton = this.mouseButton;
        if (this.directionMappings != null) {
            copy.directionMappings = new HashMap<>(this.directionMappings);
        }
        return copy;
    }
    
    // 新字段的getter和setter方法
    public String getBackgroundImage() {
        return backgroundImage;
    }

    public void setBackgroundImage(String backgroundImage) {
        this.backgroundImage = backgroundImage;
    }

    public String getBackgroundImagePressed() {
        return backgroundImagePressed;
    }

    public void setBackgroundImagePressed(String backgroundImagePressed) {
        this.backgroundImagePressed = backgroundImagePressed;
    }

    public String getZoneBackgroundImage() {
        return zoneBackgroundImage;
    }

    public void setZoneBackgroundImage(String zoneBackgroundImage) {
        this.zoneBackgroundImage = zoneBackgroundImage;
    }

    public String getStickBackgroundImage() {
        return stickBackgroundImage;
    }

    public void setStickBackgroundImage(String stickBackgroundImage) {
        this.stickBackgroundImage = stickBackgroundImage;
    }

    public String getStickBackgroundImageActive() {
        return stickBackgroundImageActive;
    }

    public void setStickBackgroundImageActive(String stickBackgroundImageActive) {
        this.stickBackgroundImageActive = stickBackgroundImageActive;
    }

    public String getKeyCode() {
        return keyCode;
    }

    public void setKeyCode(String keyCode) {
        this.keyCode = keyCode;
    }

    public List<String> getKeyCodes() {
        return keyCodes;
    }

    public void setKeyCodes(List<String> keyCodes) {
        this.keyCodes = keyCodes;
    }
    
    public void setWidth(int width) {
        this.width = width;
    }
    
    public void setHeight(int height) {
        this.height = height;
    }
    
    public void setInputOp(int inputOp) {
        this.inputOp = inputOp;
    }
    
    // 摇杆方向映射的getter和setter
    public Map<String, Integer> getDirectionMappings() {
        return directionMappings;
    }

    public void setDirectionMappings(Map<String, Integer> directionMappings) {
        this.directionMappings = directionMappings;
    }
    
    public float getScale() {
        return scale;
    }
    
    public void setScale(float scale) {
        this.scale = scale;
    }
    
    public String getMouseButton() {
        return mouseButton;
    }
    
    public void setMouseButton(String mouseButton) {
        this.mouseButton = mouseButton;
    }
    
    /**
     * 根据方向获取对应的inputOp
     * @param direction 方向字符串 "up", "down", "left", "right"
     * @return inputOp值，如果不存在则返回-1
     */
    public int getInputOpForDirection(String direction) {
        if (directionMappings != null && directionMappings.containsKey(direction)) {
            return directionMappings.get(direction);
        }
        return -1;
    }

    @Override
    public String toString() {
        return "KeyInfo{" +
                "id=" + id +
                ", top=" + top +
                ", left=" + left +
                ", width=" + width +
                ", zoom=" + zoom +
                ", text='" + text + '\'' +
                ", type='" + type + '\'' +
                ", opacity=" + opacity +
                ", click=" + click +
                ", inputOp=" + inputOp +
                ", height=" + height +
                ", composeArr=" + composeArr +
                ", zoomChange=" + zoomChange +
                ", opacityChange=" + opacityChange +
                ", textChange=" + textChange +
                ", listChange=" + listChange +
                ", backgroundImage='" + backgroundImage + '\'' +
                ", backgroundImagePressed='" + backgroundImagePressed + '\'' +
                ", zoneBackgroundImage='" + zoneBackgroundImage + '\'' +
                ", stickBackgroundImage='" + stickBackgroundImage + '\'' +
                ", stickBackgroundImageActive='" + stickBackgroundImageActive + '\'' +
                ", keyCode='" + keyCode + '\'' +
                ", keyCodes=" + keyCodes +
                '}';
    }
}
