package com.sqx.app.photo.service;

/**
 * 修复任务异步执行器
 */
public interface PhotoRepairAsyncExecutor {

    void processRepairAsync(Long taskId, String prompt);
}
