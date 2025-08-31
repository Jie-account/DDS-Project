package com.team9.fitness.service;

/**
 * 数据接收回调接口
 */
public interface DataReceivedCallback {
    void onDataReceived(String topicName, String data);
}
