package com.neusoft.NursingHome.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.neusoft.NursingHome.po.CheckOutRecord;
import com.neusoft.NursingHome.service.CheckOutRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.List;

@Component
public class CheckOutRecordApproveTool implements CustomToolExecutor {
    @Autowired
    private CheckOutRecordService checkOutRecordService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    public String getToolName() {
        return "auto_tuizhu_approve";
    }

    @Override
    public String getToolDescription() {
        return "自动退住审批，AI分析每条退住记录是否建议通过，并给出理由";
    }

    @Override
    public String getSchema() {
        return "{}"; // 无需参数
    }

    @Override
    public String execute(String input) {
        try {
            // 查询所有待审批退住记录（status=0）
            List<CheckOutRecord> records = checkOutRecordService.pageCheckOutRecordsByStatus(1L, 1000L, 0, null).getData();
            ArrayNode result = objectMapper.createArrayNode();
            for (CheckOutRecord r : records) {
                ObjectNode item = objectMapper.createObjectNode();
                item.put("checkoutId", r.getCheckoutId());
                item.put("name", r.getName());
                item.put("customerId", r.getCustomerId());
                item.put("userId", r.getUserId());
                item.put("checkoutTime", r.getCheckoutTime() == null ? null : sdf.format(r.getCheckoutTime()));
                item.put("checkoutType", r.getCheckoutType());
                item.put("checkoutReason", r.getCheckoutReason());
                item.put("status", r.getStatus());
                // 这里不做AI判断，交给大模型分析
                result.add(item);
            }
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            return "[]";
        }
    }
} 