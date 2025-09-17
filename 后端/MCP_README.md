# MCP (Model Context Protocol) 集成说明

## 概述

本项目已成功集成 MCP 协议，让 AI 可以访问护理院数据库并进行相关操作。通过 MCP 工具，AI 可以：

1. 查询数据库表结构和数据
2. 执行 SQL 查询（仅限 SELECT）
3. 进行护理院业务分析
4. 获取统计信息和报表

## 已实现的 MCP 工具

### 1. 数据库工具 (database_tool)

**功能：** 通用数据库操作工具

**支持的操作：**

- `query`: 执行 SQL 查询（仅限 SELECT 语句）
- `schema`: 获取表结构信息
- `analyze`: 分析表数据
- `tables`: 获取所有表名

**使用示例：**

```bash
# 获取所有表
GET /api/mcp/database/tables

# 获取表结构
GET /api/mcp/database/schema/{tableName}

# 执行SQL查询
POST /api/mcp/database/query?sql=SELECT * FROM user LIMIT 10
```

### 2. 护理分析工具 (nursing_analysis_tool)

**功能：** 专业的护理院业务分析工具

**支持的分析类型：**

- `bed_usage`: 床位使用率分析
- `nursing_level`: 护理等级分布分析
- `meal_analysis`: 膳食分析
- `occupancy_stats`: 入住统计
- `customer_health`: 客户健康状况分析

**使用示例：**

```bash
# 床位使用率分析
POST /api/mcp/execute
{
  "tool": "nursing_analysis_tool",
  "parameters": {
    "analysis_type": "bed_usage"
  }
}
```

## AI 聊天集成

AI 聊天功能已集成 MCP 工具，用户可以通过自然语言与 AI 交互：

### 支持的查询类型

1. **数据库查询**

   - "显示所有表"
   - "查看用户表结构"
   - "分析用户表数据"
   - "SELECT \* FROM customer"

2. **护理分析**
   - "分析床位使用率"
   - "护理等级分布分析"
   - "膳食分析"
   - "入住统计"
   - "客户健康状况分析"

### 使用方式

通过 AI 助手聊天窗口，直接输入自然语言查询：

```
用户: 分析床位使用率
AI: [返回床位使用率分析结果]

用户: 显示所有表
AI: [返回数据库表列表]

用户: SELECT * FROM customer LIMIT 5
AI: [返回查询结果]
```

## API 接口

### 1. 获取可用工具

```bash
GET /api/mcp/tools
```

### 2. 执行工具

```bash
POST /api/mcp/execute
Content-Type: application/json

{
  "tool": "tool_name",
  "parameters": {
    "param1": "value1",
    "param2": "value2"
  }
}
```

### 3. 测试接口

```bash
# 测试所有工具
GET /api/mcp/test/tools

# 测试数据库工具
GET /api/mcp/test/database

# 测试护理分析工具
GET /api/mcp/test/nursing

# 测试聊天集成
POST /api/mcp/test/chat?message=分析床位使用率
```

## 安全考虑

1. **SQL 注入防护**：只允许执行 SELECT 查询语句
2. **参数验证**：所有输入参数都经过验证
3. **错误处理**：完善的异常处理机制
4. **访问控制**：可以通过 Spring Security 进一步限制访问

## 扩展指南

### 添加新的 MCP 工具

1. 创建新的工具类，实现`ToolExecutor`接口：

```java
@Component
public class MyCustomTool implements ToolExecutor {
    @Override
    public String getName() {
        return "my_custom_tool";
    }

    @Override
    public String getDescription() {
        return "我的自定义工具描述";
    }

    @Override
    public ToolParameters getParameters() {
        return ToolParameters.builder()
            .addParameter(ToolParameter.builder()
                .name("param1")
                .type("string")
                .description("参数描述")
                .required(true)
                .build())
            .build();
    }

    @Override
    public String execute(Map<String, Object> parameters) {
        // 实现工具逻辑
        return "执行结果";
    }
}
```

2. 在`AiChatController`中添加相应的处理逻辑

### 配置说明

MCP 工具会自动被 Spring 发现和注册，无需额外配置。确保：

1. 工具类使用`@Component`注解
2. 实现`ToolExecutor`接口
3. 正确配置数据库连接

## 故障排除

### 常见问题

1. **工具未找到**

   - 检查工具类是否正确注册为 Spring Bean
   - 确认工具名称是否正确

2. **数据库连接失败**

   - 检查数据库配置
   - 确认数据库服务是否运行

3. **SQL 执行错误**
   - 检查 SQL 语法
   - 确认表名和字段名是否正确

### 日志查看

查看应用日志以获取详细错误信息：

```bash
# 查看应用日志
tail -f logs/application.log

# 查看数据库查询日志
tail -f logs/sql.log
```

## 性能优化

1. **查询优化**：使用索引优化查询性能
2. **缓存**：对频繁查询的数据进行缓存
3. **分页**：大数据量查询使用分页
4. **连接池**：合理配置数据库连接池

## 监控和告警

建议添加以下监控：

1. **工具调用统计**
2. **查询性能监控**
3. **错误率统计**
4. **资源使用监控**

## 总结

MCP 集成为护理院管理系统提供了强大的 AI 辅助功能，让 AI 能够：

- 智能分析业务数据
- 提供数据驱动的决策支持
- 自动化报表生成
- 提升用户体验

通过自然语言交互，用户可以轻松获取所需的数据分析结果，大大提升了系统的易用性和智能化水平。
