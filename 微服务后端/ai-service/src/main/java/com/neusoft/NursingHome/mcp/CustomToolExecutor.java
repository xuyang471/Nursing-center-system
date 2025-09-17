package com.neusoft.NursingHome.mcp;

/**
 * 自定义工具执行器接口
 * 用于替代Spring AI的ToolExecutor，避免依赖问题
 */
public interface CustomToolExecutor {
    /**
     * 获取工具名称
     */
    String getToolName();

    /**
     * 获取工具描述
     */
    String getToolDescription();

    /**
     * 获取工具参数schema
     */
    String getSchema();

    /**
     * 执行工具
     * @param input JSON字符串参数
     * @return 执行结果
     */
    String execute(String input);
} 