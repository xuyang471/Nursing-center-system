package com.neusoft.NursingHome.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class MCPIntegrationTest {

    @Autowired
    private MCPServer mcpServer;

    @Autowired
    private DatabaseMCPTool databaseMCPTool;

    @Autowired
    private NursingAnalysisTool nursingAnalysisTool;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    public void testMCPServerInitialization() {
        assertNotNull(mcpServer);
        assertTrue(mcpServer.getToolCount() > 0);
        assertTrue(mcpServer.hasTool("database_query"));
        assertTrue(mcpServer.hasTool("nursing_analysis"));
    }

    @Test
    public void testDatabaseQueryTool() {
        assertNotNull(databaseMCPTool);
        assertEquals("database_query", databaseMCPTool.getToolName());
        
        try {
            String input = "{\"sql\": \"SELECT COUNT(*) as total FROM customer WHERE status = 1\"}";
            String result = databaseMCPTool.execute(input);
            
            JsonNode resultNode = objectMapper.readTree(result);
            assertTrue(resultNode.has("success"));
            assertTrue(resultNode.has("data"));
            
        } catch (Exception e) {
            fail("数据库查询工具测试失败: " + e.getMessage());
        }
    }

    @Test
    public void testNursingAnalysisTool() {
        assertNotNull(nursingAnalysisTool);
        assertEquals("nursing_analysis", nursingAnalysisTool.getToolName());
        
        try {
            String input = "{\"type\": \"bed_usage\"}";
            String result = nursingAnalysisTool.execute(input);
            
            JsonNode resultNode = objectMapper.readTree(result);
            assertTrue(resultNode.has("analysisType"));
            assertEquals("bed_usage", resultNode.get("analysisType").asText());
            
        } catch (Exception e) {
            fail("护理分析工具测试失败: " + e.getMessage());
        }
    }

    @Test
    public void testToolSchemas() {
        assertNotNull(databaseMCPTool.getSchema());
        assertNotNull(nursingAnalysisTool.getSchema());
        
        // 验证schema是有效的JSON
        try {
            objectMapper.readTree(databaseMCPTool.getSchema());
            objectMapper.readTree(nursingAnalysisTool.getSchema());
        } catch (Exception e) {
            fail("工具schema格式无效: " + e.getMessage());
        }
    }

    @Test
    public void testAvailableTools() {
        var tools = mcpServer.getAvailableTools();
        assertFalse(tools.isEmpty());
        
        boolean hasDatabaseTool = tools.stream()
                .anyMatch(tool -> "database_query".equals(tool.getToolName()));
        boolean hasAnalysisTool = tools.stream()
                .anyMatch(tool -> "nursing_analysis".equals(tool.getToolName()));
        
        assertTrue(hasDatabaseTool, "应该包含数据库查询工具");
        assertTrue(hasAnalysisTool, "应该包含护理分析工具");
    }
} 