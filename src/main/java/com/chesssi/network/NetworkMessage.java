package com.chesssi.network;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

/**
 * Network message for peer-to-peer communication
 */
public class NetworkMessage {
    private static final Gson gson = new GsonBuilder().create();
    
    private MessageType type;
    private String senderId;
    private String senderName;
    private long timestamp;
    private Map<String, Object> data;
    
    public NetworkMessage() {
        this.timestamp = System.currentTimeMillis();
        this.data = new HashMap<>();
    }
    
    public NetworkMessage(MessageType type, String senderId, String senderName) {
        this();
        this.type = type;
        this.senderId = senderId;
        this.senderName = senderName;
    }
    
    public NetworkMessage(MessageType type, String senderId, String senderName, String key, Object value) {
        this(type, senderId, senderName);
        this.data.put(key, value);
    }
    
    /**
     * Add data to the message
     */
    public NetworkMessage addData(String key, Object value) {
        this.data.put(key, value);
        return this;
    }
    
    /**
     * Get data from the message
     */
    @SuppressWarnings("unchecked")
    public <T> T getData(String key, Class<T> type) {
        Object value = data.get(key);
        if (value == null) return null;
        
        // Handle numeric conversions
        if (type == Integer.class && value instanceof Double) {
            return (T) Integer.valueOf(((Double) value).intValue());
        }
        if (type == Long.class && value instanceof Double) {
            return (T) Long.valueOf(((Double) value).longValue());
        }
        
        return (T) value;
    }
    
    /**
     * Get string data
     */
    public String getString(String key) {
        return getData(key, String.class);
    }
    
    /**
     * Get integer data
     */
    public Integer getInt(String key) {
        return getData(key, Integer.class);
    }
    
    /**
     * Serialize to JSON
     */
    public String toJson() {
        return gson.toJson(this);
    }
    
    /**
     * Deserialize from JSON
     */
    public static NetworkMessage fromJson(String json) {
        return gson.fromJson(json, NetworkMessage.class);
    }
    
    // Getters and Setters
    public MessageType getType() {
        return type;
    }
    
    public void setType(MessageType type) {
        this.type = type;
    }
    
    public String getSenderId() {
        return senderId;
    }
    
    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }
    
    public String getSenderName() {
        return senderName;
    }
    
    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public Map<String, Object> getData() {
        return data;
    }
    
    public void setData(Map<String, Object> data) {
        this.data = data;
    }
    
    @Override
    public String toString() {
        return "NetworkMessage{" +
                "type=" + type +
                ", sender=" + senderName +
                ", timestamp=" + timestamp +
                ", data=" + data +
                '}';
    }
}
